package io.floci.testcontainers;

import com.github.dockerjava.api.command.CreateContainerCmd;
import com.github.dockerjava.api.command.InspectVolumeResponse;
import com.github.dockerjava.api.exception.NotFoundException;
import com.github.dockerjava.api.model.Bind;
import com.github.dockerjava.api.model.Container;
import io.floci.testcontainers.config.*;
import io.floci.testcontainers.config.services.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.BindMode;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.Transferable;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.ResourceReaper;
import org.testcontainers.utility.TestcontainersConfiguration;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Testcontainers module for <a href="https://github.com/floci-io/floci">Floci</a> — a
 * free, open-source local AWS emulator.
 *
 * <p>Starts a Floci container that exposes all emulated AWS services on a single HTTP
 * endpoint. Use {@link #getEndpoint()} to obtain the URL for configuring AWS SDK clients.
 *
 * <p>Container-based services (RDS, ElastiCache, Lambda, ECS, and others) require access to the
 * Docker daemon. This module automatically mounts the Docker socket only when at least one
 * currently enabled service actually needs it.
 * Sibling containers created by Floci (e.g. PostgreSQL for RDS) are accessible on the Docker
 * host via their mapped ports. Use {@link #withDockerSocket(boolean)} to override this
 * auto-detection, e.g. to opt out entirely regardless of which services are enabled.
 *
 * <pre>{@code
 * try (FlociContainer floci = new FlociContainer()) {
 *     floci.start();
 *     String endpoint = floci.getEndpoint();
 *     // configure your AWS SDK client with the endpoint
 * }
 * }</pre>
 */
public class FlociContainer extends GenericContainer<FlociContainer> {

    private static final Logger logger = LoggerFactory.getLogger(FlociContainer.class);

    private static final DockerImageName DEFAULT_IMAGE_NAME = DockerImageName.parse("floci/floci");
    private static final String DEFAULT_TAG = "latest";

    /**
     * Default port used to startup Floci container
     */
    public static final int PORT = 4566;

    private static final String DOCKER_SOCKET_PATH = "/var/run/docker.sock";
    private static final int STOP_TIMEOUT_SECONDS = 30;
    private static final String CHILD_RESOURCE_LABEL = "io.floci.testcontainers.instance";
    private static final Pattern EXTRA_LABEL_ENV = Pattern.compile("FLOCI_DOCKER_EXTRA_LABELS_([0-9]+)__.*");

    private static final String DEFAULT_REGION = "us-east-1";
    private static final String DEFAULT_AVAILABILITY_ZONE = "us-east-1a";
    private static final String DEFAULT_ACCOUNT_ID = "000000000000";
    private static final String DEFAULT_ACCESS_KEY = "test";
    private static final String DEFAULT_SECRET_KEY = "test";

    private static final String AI_MOCK_CONFIG_FILE_PREFIX = "/tmp/floci-ai-mock-config-";
    private static final String AI_MOCK_CONFIG_FILE_SUFFIX = ".json";

    private final Map<String, String> childResourceLabels = Map.of(CHILD_RESOURCE_LABEL, UUID.randomUUID().toString());

    // explicit override from withDockerSocket(), which takes full precedence of auto-detection mode
    private Boolean dockerSocketOverride;

    // Shared AI mock-response configuration: either an explicit container path (withAiMockConfigFile)
    // or a generated path pointing at the content copied into the container (withAiMockConfig).
    private String aiMockConfigFile;
    private String aiMockConfig;

    private TlsConfig tlsConfig = TlsConfig.builder().build();
    private StorageConfig storageConfig = StorageConfig.builder().build();
    private DuckDbConfig duckDbConfig = DuckDbConfig.builder().build();
    private SecurityConfig securityConfig = SecurityConfig.builder().build();
    private ProtocolsConfig protocolsConfig = ProtocolsConfig.builder().build();
    private AuthConfig authConfig = AuthConfig.builder().build();
    private InitHooksConfig initHooksConfig = InitHooksConfig.builder().build();
    private PartitionsConfig partitionsConfig = PartitionsConfig.builder().build();
    private NetworkConfig networkConfig = NetworkConfig.builder().build();

    // Services config
    private AcmConfig acmConfig = AcmConfig.builder().build();
    private ApiGatewayConfig apiGatewayConfig = ApiGatewayConfig.builder().build();
    private ApiGatewayV2Config apiGatewayV2Config = ApiGatewayV2Config.builder().build();
    private AppConfigConfig appConfigConfig = AppConfigConfig.builder().build();
    private AppConfigDataConfig appConfigDataConfig = AppConfigDataConfig.builder().build();
    private AppSyncConfig appSyncConfig = AppSyncConfig.builder().build();
    private CloudFormationConfig cloudFormationConfig = CloudFormationConfig.builder().build();
    private CloudFrontConfig cloudFrontConfig = CloudFrontConfig.builder().build();
    private CloudMapConfig cloudMapConfig = CloudMapConfig.builder().build();
    private CloudTrailConfig cloudTrailConfig = CloudTrailConfig.builder().build();
    private CloudWatchLogsConfig cloudWatchLogsConfig = CloudWatchLogsConfig.builder().build();
    private CloudWatchMetricsConfig cloudWatchMetricsConfig = CloudWatchMetricsConfig.builder().build();
    private CognitoConfig cognitoConfig = CognitoConfig.builder().build();
    private ConfigServiceConfig configServiceConfig = ConfigServiceConfig.builder().build();
    private DynamoDbConfig dynamoDbConfig = DynamoDbConfig.builder().build();
    private Ec2Config ec2Config = Ec2Config.builder().build();
    private EcrConfig ecrConfig = EcrConfig.builder().build();
    private EcsConfig ecsConfig = EcsConfig.builder().build();
    private ElastiCacheConfig elastiCacheConfig = ElastiCacheConfig.builder().build();
    private EventBridgeConfig eventBridgeConfig = EventBridgeConfig.builder().build();
    private IamConfig iamConfig = IamConfig.builder().build();
    private KinesisConfig kinesisConfig = KinesisConfig.builder().build();
    private KmsConfig kmsConfig = KmsConfig.builder().build();
    private LambdaConfig lambdaConfig = LambdaConfig.builder().build();
    private OpenSearchConfig openSearchConfig = OpenSearchConfig.builder().build();
    private RdsConfig rdsConfig = RdsConfig.builder().build();
    private S3Config s3Config = S3Config.builder().build();
    private SchedulerConfig schedulerConfig = SchedulerConfig.builder().build();
    private SecretsManagerConfig secretsManagerConfig = SecretsManagerConfig.builder().build();
    private SesConfig sesConfig = SesConfig.builder().build();
    private SnsConfig snsConfig = SnsConfig.builder().build();
    private SqsConfig sqsConfig = SqsConfig.builder().build();
    private SsmConfig ssmConfig = SsmConfig.builder().build();
    private StepFunctionsConfig stepFunctionsConfig = StepFunctionsConfig.builder().build();
    private MskConfig mskConfig = MskConfig.builder().build();
    private FirehoseConfig firehoseConfig = FirehoseConfig.builder().build();
    private AthenaConfig athenaConfig = AthenaConfig.builder().build();
    private GlueConfig glueConfig = GlueConfig.builder().build();
    private ResourceGroupsTaggingConfig resourceGroupsTaggingConfig = ResourceGroupsTaggingConfig.builder().build();
    private BedrockAgentCoreConfig bedrockAgentCoreConfig = BedrockAgentCoreConfig.builder().build();
    private BedrockAgentCoreControlConfig bedrockAgentCoreControlConfig = BedrockAgentCoreControlConfig.builder().build();
    private BedrockRuntimeConfig bedrockRuntimeConfig = BedrockRuntimeConfig.builder().build();
    private PipesConfig pipesConfig = PipesConfig.builder().build();
    private EksConfig eksConfig = EksConfig.builder().build();
    private CodeBuildConfig codeBuildConfig = CodeBuildConfig.builder().build();
    private CodeDeployConfig codeDeployConfig = CodeDeployConfig.builder().build();
    private ElbV2Config elbV2Config = ElbV2Config.builder().build();
    private BackupConfig backupConfig = BackupConfig.builder().build();
    private TransferFamilyConfig transferFamilyConfig = TransferFamilyConfig.builder().build();
    private Route53Config route53Config = Route53Config.builder().build();
    private TextractConfig textractConfig = TextractConfig.builder().build();
    private PricingConfig pricingConfig = PricingConfig.builder().build();
    private NeptuneConfig neptuneConfig = NeptuneConfig.builder().build();
    private CostExplorerConfig costExplorerConfig = CostExplorerConfig.builder().build();
    private CurConfig curConfig = CurConfig.builder().build();
    private BcmDataExportsConfig bcmDataExportsConfig = BcmDataExportsConfig.builder().build();
    private BatchConfig batchConfig = BatchConfig.builder().build();
    private RdsDataConfig rdsDataConfig = RdsDataConfig.builder().build();
    private DocumentDbConfig documentDbConfig = DocumentDbConfig.builder().build();
    private EmrConfig emrConfig = EmrConfig.builder().build();
    private WafV2Config wafV2Config = WafV2Config.builder().build();
    private IotConfig iotConfig = IotConfig.builder().build();
    private IotDataConfig iotDataConfig = IotDataConfig.builder().build();
    private LightsailConfig lightsailConfig = LightsailConfig.builder().build();
    private CloudControlConfig cloudControlConfig = CloudControlConfig.builder().build();
    private S3VectorsConfig s3VectorsConfig = S3VectorsConfig.builder().build();
    private ElasticBeanstalkConfig elasticBeanstalkConfig = ElasticBeanstalkConfig.builder().build();
    private CodePipelineConfig codePipelineConfig = CodePipelineConfig.builder().build();
    private AmazonMqConfig amazonMqConfig = AmazonMqConfig.builder().build();
    private MemoryDbConfig memoryDbConfig = MemoryDbConfig.builder().build();
    private RumConfig rumConfig = RumConfig.builder().build();
    private S3TablesConfig s3TablesConfig = S3TablesConfig.builder().build();
    private ApplicationAutoScalingConfig applicationAutoScalingConfig = ApplicationAutoScalingConfig.builder().build();
    private SwfConfig swfConfig = SwfConfig.builder().build();
    private KinesisAnalyticsConfig kinesisAnalyticsConfig = KinesisAnalyticsConfig.builder().build();
    private MwaaConfig mwaaConfig = MwaaConfig.builder().build();
    private GuardDutyConfig guardDutyConfig = GuardDutyConfig.builder().build();
    private CloudHsmV2Config cloudHsmV2Config = CloudHsmV2Config.builder().build();
    private EmrServerlessConfig emrServerlessConfig = EmrServerlessConfig.builder().build();
    private FisConfig fisConfig = FisConfig.builder().build();
    private ConnectConfig connectConfig = ConnectConfig.builder().build();
    private SsoAdminConfig ssoAdminConfig = SsoAdminConfig.builder().build();
    private ApsConfig apsConfig = ApsConfig.builder().build();
    private CodeGuruReviewerConfig codeGuruReviewerConfig = CodeGuruReviewerConfig.builder().build();
    private ControlTowerConfig controlTowerConfig = ControlTowerConfig.builder().build();
    private Route53ResolverConfig route53ResolverConfig = Route53ResolverConfig.builder().build();
    private NetworkFirewallConfig networkFirewallConfig = NetworkFirewallConfig.builder().build();
    private ServiceCatalogConfig serviceCatalogConfig = ServiceCatalogConfig.builder().build();
    private ServiceQuotasConfig serviceQuotasConfig = ServiceQuotasConfig.builder().build();
    private RamConfig ramConfig = RamConfig.builder().build();
    private LakeFormationConfig lakeFormationConfig = LakeFormationConfig.builder().build();
    private EfsConfig efsConfig = EfsConfig.builder().build();
    private ResourceExplorer2Config resourceExplorer2Config = ResourceExplorer2Config.builder().build();
    private RedshiftConfig redshiftConfig = RedshiftConfig.builder().build();
    private OrganizationsConfig organizationsConfig = OrganizationsConfig.builder().build();
    private ComprehendConfig comprehendConfig = ComprehendConfig.builder().build();
    private RekognitionConfig rekognitionConfig = RekognitionConfig.builder().build();
    private TranscribeConfig transcribeConfig = TranscribeConfig.builder().build();
    private RedshiftDataConfig redshiftDataConfig = RedshiftDataConfig.builder().build();
    private RedshiftServerlessConfig redshiftServerlessConfig = RedshiftServerlessConfig.builder().build();
    private BedrockConfig bedrockConfig = BedrockConfig.builder().build();
    private TranslateConfig translateConfig = TranslateConfig.builder().build();
    private OamConfig oamConfig = OamConfig.builder().build();
    private BcmPricingCalculatorConfig bcmPricingCalculatorConfig = BcmPricingCalculatorConfig.builder().build();
    private TimestreamInfluxDbConfig timestreamInfluxDbConfig = TimestreamInfluxDbConfig.builder().build();
    private SageMakerConfig sageMakerConfig = SageMakerConfig.builder().build();
    private SsoOidcConfig ssoOidcConfig = SsoOidcConfig.builder().build();
    private Macie2Config macie2Config = Macie2Config.builder().build();
    private AccountConfig accountConfig = AccountConfig.builder().build();
    private AccessAnalyzerConfig accessAnalyzerConfig = AccessAnalyzerConfig.builder().build();
    private IdentityStoreConfig identityStoreConfig = IdentityStoreConfig.builder().build();
    private BudgetsConfig budgetsConfig = BudgetsConfig.builder().build();
    private Inspector2Config inspector2Config = Inspector2Config.builder().build();
    private SecurityHubConfig securityHubConfig = SecurityHubConfig.builder().build();
    private DetectiveConfig detectiveConfig = DetectiveConfig.builder().build();
    private VerifiedPermissionsConfig verifiedPermissionsConfig = VerifiedPermissionsConfig.builder().build();
    private ControlCatalogConfig controlCatalogConfig = ControlCatalogConfig.builder().build();
    private AppIntegrationsConfig appIntegrationsConfig = AppIntegrationsConfig.builder().build();
    private DlmConfig dlmConfig = DlmConfig.builder().build();
    private CognitoIdentityConfig cognitoIdentityConfig = CognitoIdentityConfig.builder().build();
    private GlobalAcceleratorConfig globalAcceleratorConfig = GlobalAcceleratorConfig.builder().build();
    private DataSyncConfig dataSyncConfig = DataSyncConfig.builder().build();
    private CodeArtifactConfig codeArtifactConfig = CodeArtifactConfig.builder().build();
    private MarketplaceConfig marketplaceConfig = MarketplaceConfig.builder().build();
    private DmsConfig dmsConfig = DmsConfig.builder().build();
    private ElbConfig elbConfig = ElbConfig.builder().build();
    private DsqlConfig dsqlConfig = DsqlConfig.builder().build();
    private EventBridgeV2Config eventBridgeV2Config = EventBridgeV2Config.builder().build();
    private PaymentCryptographyConfig paymentCryptographyConfig = PaymentCryptographyConfig.builder().build();
    private ResourceGroupsConfig resourceGroupsConfig = ResourceGroupsConfig.builder().build();
    private SignerConfig signerConfig = SignerConfig.builder().build();
    private XrayConfig xrayConfig = XrayConfig.builder().build();
    private Ec2InstanceConnectConfig ec2InstanceConnectConfig = Ec2InstanceConnectConfig.builder().build();
    private QuickSightConfig quickSightConfig = QuickSightConfig.builder().build();

    private final List<ServiceConfigAccessor<?>> serviceConfigAccessors = List.<ServiceConfigAccessor<?>>of(
            new ServiceConfigAccessor<>(() -> acmConfig, c -> acmConfig = c),
            new ServiceConfigAccessor<>(() -> apiGatewayConfig, c -> apiGatewayConfig = c),
            new ServiceConfigAccessor<>(() -> apiGatewayV2Config, c -> apiGatewayV2Config = c),
            new ServiceConfigAccessor<>(() -> appConfigConfig, c -> appConfigConfig = c),
            new ServiceConfigAccessor<>(() -> appConfigDataConfig, c -> appConfigDataConfig = c),
            new ServiceConfigAccessor<>(() -> appSyncConfig, c -> appSyncConfig = c),
            new ServiceConfigAccessor<>(() -> cloudFormationConfig, c -> cloudFormationConfig = c),
            new ServiceConfigAccessor<>(() -> cloudFrontConfig, c -> cloudFrontConfig = c),
            new ServiceConfigAccessor<>(() -> cloudMapConfig, c -> cloudMapConfig = c),
            new ServiceConfigAccessor<>(() -> cloudWatchLogsConfig, c -> cloudWatchLogsConfig = c),
            new ServiceConfigAccessor<>(() -> cloudWatchMetricsConfig, c -> cloudWatchMetricsConfig = c),
            new ServiceConfigAccessor<>(() -> cognitoConfig, c -> cognitoConfig = c),
            new ServiceConfigAccessor<>(() -> configServiceConfig, c -> configServiceConfig = c),
            new ServiceConfigAccessor<>(() -> dynamoDbConfig, c -> dynamoDbConfig = c),
            new ServiceConfigAccessor<>(() -> ec2Config, c -> ec2Config = c),
            new ServiceConfigAccessor<>(() -> ecrConfig, c -> ecrConfig = c),
            new ServiceConfigAccessor<>(() -> ecsConfig, c -> ecsConfig = c),
            new ServiceConfigAccessor<>(() -> elastiCacheConfig, c -> elastiCacheConfig = c),
            new ServiceConfigAccessor<>(() -> eventBridgeConfig, c -> eventBridgeConfig = c),
            new ServiceConfigAccessor<>(() -> iamConfig, c -> iamConfig = c),
            new ServiceConfigAccessor<>(() -> kinesisConfig, c -> kinesisConfig = c),
            new ServiceConfigAccessor<>(() -> kmsConfig, c -> kmsConfig = c),
            new ServiceConfigAccessor<>(() -> lambdaConfig, c -> lambdaConfig = c),
            new ServiceConfigAccessor<>(() -> openSearchConfig, c -> openSearchConfig = c),
            new ServiceConfigAccessor<>(() -> rdsConfig, c -> rdsConfig = c),
            new ServiceConfigAccessor<>(() -> s3Config, c -> s3Config = c),
            new ServiceConfigAccessor<>(() -> schedulerConfig, c -> schedulerConfig = c),
            new ServiceConfigAccessor<>(() -> secretsManagerConfig, c -> secretsManagerConfig = c),
            new ServiceConfigAccessor<>(() -> sesConfig, c -> sesConfig = c),
            new ServiceConfigAccessor<>(() -> snsConfig, c -> snsConfig = c),
            new ServiceConfigAccessor<>(() -> sqsConfig, c -> sqsConfig = c),
            new ServiceConfigAccessor<>(() -> ssmConfig, c -> ssmConfig = c),
            new ServiceConfigAccessor<>(() -> stepFunctionsConfig, c -> stepFunctionsConfig = c),
            new ServiceConfigAccessor<>(() -> mskConfig, c -> mskConfig = c),
            new ServiceConfigAccessor<>(() -> firehoseConfig, c -> firehoseConfig = c),
            new ServiceConfigAccessor<>(() -> athenaConfig, c -> athenaConfig = c),
            new ServiceConfigAccessor<>(() -> glueConfig, c -> glueConfig = c),
            new ServiceConfigAccessor<>(() -> resourceGroupsTaggingConfig, c -> resourceGroupsTaggingConfig = c),
            new ServiceConfigAccessor<>(() -> bedrockAgentCoreConfig, c -> bedrockAgentCoreConfig = c),
            new ServiceConfigAccessor<>(() -> bedrockAgentCoreControlConfig, c -> bedrockAgentCoreControlConfig = c),
            new ServiceConfigAccessor<>(() -> bedrockRuntimeConfig, c -> bedrockRuntimeConfig = c),
            new ServiceConfigAccessor<>(() -> pipesConfig, c -> pipesConfig = c),
            new ServiceConfigAccessor<>(() -> eksConfig, c -> eksConfig = c),
            new ServiceConfigAccessor<>(() -> codeBuildConfig, c -> codeBuildConfig = c),
            new ServiceConfigAccessor<>(() -> codeDeployConfig, c -> codeDeployConfig = c),
            new ServiceConfigAccessor<>(() -> elbV2Config, c -> elbV2Config = c),
            new ServiceConfigAccessor<>(() -> backupConfig, c -> backupConfig = c),
            new ServiceConfigAccessor<>(() -> transferFamilyConfig, c -> transferFamilyConfig = c),
            new ServiceConfigAccessor<>(() -> route53Config, c -> route53Config = c),
            new ServiceConfigAccessor<>(() -> textractConfig, c -> textractConfig = c),
            new ServiceConfigAccessor<>(() -> pricingConfig, c -> pricingConfig = c),
            new ServiceConfigAccessor<>(() -> neptuneConfig, c -> neptuneConfig = c),
            new ServiceConfigAccessor<>(() -> costExplorerConfig, c -> costExplorerConfig = c),
            new ServiceConfigAccessor<>(() -> curConfig, c -> curConfig = c),
            new ServiceConfigAccessor<>(() -> bcmDataExportsConfig, c -> bcmDataExportsConfig = c),
            new ServiceConfigAccessor<>(() -> cloudTrailConfig, c -> cloudTrailConfig = c),
            new ServiceConfigAccessor<>(() -> batchConfig, c -> batchConfig = c),
            new ServiceConfigAccessor<>(() -> rdsDataConfig, c -> rdsDataConfig = c),
            new ServiceConfigAccessor<>(() -> documentDbConfig, c -> documentDbConfig = c),
            new ServiceConfigAccessor<>(() -> emrConfig, c -> emrConfig = c),
            new ServiceConfigAccessor<>(() -> wafV2Config, c -> wafV2Config = c),
            new ServiceConfigAccessor<>(() -> iotConfig, c -> iotConfig = c),
            new ServiceConfigAccessor<>(() -> iotDataConfig, c -> iotDataConfig = c),
            new ServiceConfigAccessor<>(() -> lightsailConfig, c -> lightsailConfig = c),
            new ServiceConfigAccessor<>(() -> cloudControlConfig, c -> cloudControlConfig = c),
            new ServiceConfigAccessor<>(() -> s3VectorsConfig, c -> s3VectorsConfig = c),
            new ServiceConfigAccessor<>(() -> elasticBeanstalkConfig, c -> elasticBeanstalkConfig = c),
            new ServiceConfigAccessor<>(() -> codePipelineConfig, c -> codePipelineConfig = c),
            new ServiceConfigAccessor<>(() -> amazonMqConfig, c -> amazonMqConfig = c),
            new ServiceConfigAccessor<>(() -> memoryDbConfig, c -> memoryDbConfig = c),
            new ServiceConfigAccessor<>(() -> rumConfig, c -> rumConfig = c),
            new ServiceConfigAccessor<>(() -> s3TablesConfig, c -> s3TablesConfig = c),
            new ServiceConfigAccessor<>(() -> applicationAutoScalingConfig, c -> applicationAutoScalingConfig = c),
            new ServiceConfigAccessor<>(() -> swfConfig, c -> swfConfig = c),
            new ServiceConfigAccessor<>(() -> kinesisAnalyticsConfig, c -> kinesisAnalyticsConfig = c),
            new ServiceConfigAccessor<>(() -> mwaaConfig, c -> mwaaConfig = c),
            new ServiceConfigAccessor<>(() -> guardDutyConfig, c -> guardDutyConfig = c),
            new ServiceConfigAccessor<>(() -> cloudHsmV2Config, c -> cloudHsmV2Config = c),
            new ServiceConfigAccessor<>(() -> emrServerlessConfig, c -> emrServerlessConfig = c),
            new ServiceConfigAccessor<>(() -> fisConfig, c -> fisConfig = c),
            new ServiceConfigAccessor<>(() -> connectConfig, c -> connectConfig = c),
            new ServiceConfigAccessor<>(() -> ssoAdminConfig, c -> ssoAdminConfig = c),
            new ServiceConfigAccessor<>(() -> apsConfig, c -> apsConfig = c),
            new ServiceConfigAccessor<>(() -> codeGuruReviewerConfig, c -> codeGuruReviewerConfig = c),
            new ServiceConfigAccessor<>(() -> controlTowerConfig, c -> controlTowerConfig = c),
            new ServiceConfigAccessor<>(() -> route53ResolverConfig, c -> route53ResolverConfig = c),
            new ServiceConfigAccessor<>(() -> networkFirewallConfig, c -> networkFirewallConfig = c),
            new ServiceConfigAccessor<>(() -> serviceCatalogConfig, c -> serviceCatalogConfig = c),
            new ServiceConfigAccessor<>(() -> serviceQuotasConfig, c -> serviceQuotasConfig = c),
            new ServiceConfigAccessor<>(() -> ramConfig, c -> ramConfig = c),
            new ServiceConfigAccessor<>(() -> lakeFormationConfig, c -> lakeFormationConfig = c),
            new ServiceConfigAccessor<>(() -> efsConfig, c -> efsConfig = c),
            new ServiceConfigAccessor<>(() -> resourceExplorer2Config, c -> resourceExplorer2Config = c),
            new ServiceConfigAccessor<>(() -> redshiftConfig, c -> redshiftConfig = c),
            new ServiceConfigAccessor<>(() -> organizationsConfig, c -> organizationsConfig = c),
            new ServiceConfigAccessor<>(() -> comprehendConfig, c -> comprehendConfig = c),
            new ServiceConfigAccessor<>(() -> rekognitionConfig, c -> rekognitionConfig = c),
            new ServiceConfigAccessor<>(() -> transcribeConfig, c -> transcribeConfig = c),
            new ServiceConfigAccessor<>(() -> redshiftDataConfig, c -> redshiftDataConfig = c),
            new ServiceConfigAccessor<>(() -> redshiftServerlessConfig, c -> redshiftServerlessConfig = c),
            new ServiceConfigAccessor<>(() -> bedrockConfig, c -> bedrockConfig = c),
            new ServiceConfigAccessor<>(() -> translateConfig, c -> translateConfig = c),
            new ServiceConfigAccessor<>(() -> oamConfig, c -> oamConfig = c),
            new ServiceConfigAccessor<>(() -> bcmPricingCalculatorConfig, c -> bcmPricingCalculatorConfig = c),
            new ServiceConfigAccessor<>(() -> timestreamInfluxDbConfig, c -> timestreamInfluxDbConfig = c),
            new ServiceConfigAccessor<>(() -> sageMakerConfig, c -> sageMakerConfig = c),
            new ServiceConfigAccessor<>(() -> ssoOidcConfig, c -> ssoOidcConfig = c),
            new ServiceConfigAccessor<>(() -> macie2Config, c -> macie2Config = c),
            new ServiceConfigAccessor<>(() -> accountConfig, c -> accountConfig = c),
            new ServiceConfigAccessor<>(() -> accessAnalyzerConfig, c -> accessAnalyzerConfig = c),
            new ServiceConfigAccessor<>(() -> identityStoreConfig, c -> identityStoreConfig = c),
            new ServiceConfigAccessor<>(() -> budgetsConfig, c -> budgetsConfig = c),
            new ServiceConfigAccessor<>(() -> inspector2Config, c -> inspector2Config = c),
            new ServiceConfigAccessor<>(() -> securityHubConfig, c -> securityHubConfig = c),
            new ServiceConfigAccessor<>(() -> detectiveConfig, c -> detectiveConfig = c),
            new ServiceConfigAccessor<>(() -> verifiedPermissionsConfig, c -> verifiedPermissionsConfig = c),
            new ServiceConfigAccessor<>(() -> controlCatalogConfig, c -> controlCatalogConfig = c),
            new ServiceConfigAccessor<>(() -> appIntegrationsConfig, c -> appIntegrationsConfig = c),
            new ServiceConfigAccessor<>(() -> dlmConfig, c -> dlmConfig = c),
            new ServiceConfigAccessor<>(() -> cognitoIdentityConfig, c -> cognitoIdentityConfig = c),
            new ServiceConfigAccessor<>(() -> globalAcceleratorConfig, c -> globalAcceleratorConfig = c),
            new ServiceConfigAccessor<>(() -> dataSyncConfig, c -> dataSyncConfig = c),
            new ServiceConfigAccessor<>(() -> codeArtifactConfig, c -> codeArtifactConfig = c),
            new ServiceConfigAccessor<>(() -> marketplaceConfig, c -> marketplaceConfig = c),
            new ServiceConfigAccessor<>(() -> dmsConfig, c -> dmsConfig = c),
            new ServiceConfigAccessor<>(() -> elbConfig, c -> elbConfig = c),
            new ServiceConfigAccessor<>(() -> dsqlConfig, c -> dsqlConfig = c),
            new ServiceConfigAccessor<>(() -> eventBridgeV2Config, c -> eventBridgeV2Config = c),
            new ServiceConfigAccessor<>(() -> paymentCryptographyConfig, c -> paymentCryptographyConfig = c),
            new ServiceConfigAccessor<>(() -> resourceGroupsConfig, c -> resourceGroupsConfig = c),
            new ServiceConfigAccessor<>(() -> signerConfig, c -> signerConfig = c),
            new ServiceConfigAccessor<>(() -> xrayConfig, c -> xrayConfig = c),
            new ServiceConfigAccessor<>(() -> ec2InstanceConnectConfig, c -> ec2InstanceConnectConfig = c),
            new ServiceConfigAccessor<>(() -> quickSightConfig, c -> quickSightConfig = c)
    );

    /**
     * Creates a new Floci container with the default image ({@code floci/floci:latest}).
     */
    public FlociContainer() {
        this(DEFAULT_IMAGE_NAME.withTag(DEFAULT_TAG));
    }

    /**
     * Creates a new Floci container with the specified image name.
     *
     * @param dockerImageName the Docker image name (must be compatible with {@code floci/floci})
     */
    public FlociContainer(String dockerImageName) {
        this(DockerImageName.parse(dockerImageName));
    }

    /**
     * Creates a new Floci container with the specified Docker image name.
     *
     * @param dockerImageName the Docker image name
     */
    public FlociContainer(DockerImageName dockerImageName) {
        super(dockerImageName);
        dockerImageName.assertCompatibleWith(DEFAULT_IMAGE_NAME);
        withCreateContainerCmdModifier(this::configureChildResourceCleanup);

        // Configure observability and healthcheck
        withLogLevel(Level.WARN);
        waitingFor(Wait.forHttp("/_floci/init")
                .forPort(PORT)
                .forStatusCode(200)
                .forResponsePredicate(response -> response.matches("(?s).*\"ready\"\\s*:\\s*true.*"))
                .withStartupTimeout(Duration.ofSeconds(30)));

        // Configure ports, env vars and file mounts
        configureExposedPorts();
        configureEnvVars();
        configureFileMounts();
    }

    /**
     * Finalizes container configuration right before creation, once every {@code with*Config(...)} call
     * the caller is going to make has already happened. Used to conditionally mount the Docker socket
     * (see {@link #shouldBindDockerSocket()}), since that decision depends on the final state of all
     * service configurations rather than any single one of them.
     */
    @Override
    protected void configure() {
        super.configure();

        Optional<Bind> dockerSocketBinding = findDockerSocketBinding();
        if (shouldBindDockerSocket()) {
            if (dockerSocketBinding.isEmpty()) {
                // Allow creation of child container instances (e.g. for ECS or RDS service)
                withFileSystemBind(DockerClientFactory.instance().getRemoteDockerUnixSocketPath(), DOCKER_SOCKET_PATH);
            }
        } else {
            dockerSocketBinding.ifPresent(bind -> getBinds().remove(bind));

            if (isDockerSocketRequiredByServices()) {
                logger().warn("There are services requiring a Docker socket, but the FlociContainer is configured to not mount it. This may cause failures in those services.");
            }
        }
    }

    private void configureChildResourceCleanup(CreateContainerCmd command) {
        if (isReusable()) {
            // Registering reusable children would reap them on JVM exit; unique labels would also prevent reuse.
            return;
        }

        // Register before Floci can create children. The same instance label scopes explicit cleanup
        // so stopping one Floci container leaves other instances in the same JVM alone.
        ResourceReaper.instance().registerLabelsFilterForCleanup(childResourceLabels);

        List<String> environment = new ArrayList<>(Arrays.asList(command.getEnv()));
        int index = 0;
        for (String entry : environment) {
            Matcher matcher = EXTRA_LABEL_ENV.matcher(entry);
            if (matcher.matches()) {
                index = Math.max(index, Integer.parseInt(matcher.group(1)) + 1);
            }
        }
        String prefix = "FLOCI_DOCKER_EXTRA_LABELS_" + index + "__";
        environment.add(prefix + "KEY=" + CHILD_RESOURCE_LABEL);
        environment.add(prefix + "VALUE=" + childResourceLabels.get(CHILD_RESOURCE_LABEL));
        command.withEnv(environment);
    }

    private boolean isReusable() {
        return isShouldBeReused() && TestcontainersConfiguration.getInstance().environmentSupportsReuse();
    }

    @Override
    public void stop() {
        // Testcontainers reuse requires callers to avoid stop/close; explicit stop still removes the emulator.
        boolean cleanUpChildren = getContainerId() != null && !isReusable();
        preparePersistentStorageForCleanup();
        stopGracefully();
        super.stop();
        try {
            if (cleanUpChildren) {
                // Sweep after the emulator stops creating children, without waiting for Ryuk at JVM exit.
                removeChildResources();
            }
        } finally {
            deletePersistentStorage();
        }
    }

    private void removeChildResources() {
        for (Container container : dockerClient.listContainersCmd()
                .withShowAll(true)
                .withLabelFilter(childResourceLabels)
                .exec()) {
            try {
                dockerClient.removeContainerCmd(container.getId()).withForce(true).withRemoveVolumes(true).exec();
            } catch (NotFoundException ignored) {
                // Floci's shutdown hooks or Ryuk may have already removed this container.
            } catch (RuntimeException e) {
                logger.warn("Failed to remove Floci child container {}", container.getId(), e);
            }
        }
        // Docker's container removal only deletes anonymous volumes, so named volumes need a separate pass.
        for (InspectVolumeResponse volume : dockerClient.listVolumesCmd()
                .withFilter("label", List.of(CHILD_RESOURCE_LABEL + "=" + childResourceLabels.get(CHILD_RESOURCE_LABEL)))
                .exec().getVolumes()) {
            try {
                dockerClient.removeVolumeCmd(volume.getName()).exec();
            } catch (NotFoundException ignored) {
                // Container removal or Ryuk may have already removed this volume.
            } catch (RuntimeException e) {
                logger.warn("Failed to remove Floci child volume {}", volume.getName(), e);
            }
        }
    }

    private void stopGracefully() {
        if (!isRunning()) {
            return;
        }

        try {
            dockerClient.stopContainerCmd(getContainerId())
                    .withTimeout(STOP_TIMEOUT_SECONDS)
                    .exec();
        } catch (RuntimeException e) {
            logger.warn("Failed to stop Floci gracefully; forcing container removal", e);
        }
    }

    /**
     * Returns the endpoint URL for connecting to Floci (e.g. {@code http://localhost:32781}).
     *
     * @return the endpoint URL
     */
    public String getEndpoint() {
        return String.format("http://%s:%d", getHost(), getMappedPort(PORT));
    }

    /**
     * Returns the configured AWS region. Defaults to {@value DEFAULT_REGION}.
     *
     * @return the AWS region
     */
    public String getRegion() {
        return getEnvMap().getOrDefault("FLOCI_DEFAULT_REGION", DEFAULT_REGION);
    }

    /**
     * Returns the AWS access key to use with this instance. Defaults to {@value DEFAULT_ACCESS_KEY}.
     *
     * @return the access key
     */
    public String getAccessKey() {
        return DEFAULT_ACCESS_KEY;
    }

    /**
     * Returns the AWS secret key to use with this instance. Defaults to {@value DEFAULT_SECRET_KEY}.
     *
     * @return the secret key
     */
    public String getSecretKey() {
        return DEFAULT_SECRET_KEY;
    }

    /**
     * Sets the AWS region for this Floci instance.
     *
     * @param region the AWS region (e.g. {@code eu-west-1})
     * @return this container instance
     */
    public FlociContainer withRegion(String region) {
        return withEnv("FLOCI_DEFAULT_REGION", region);
    }

    /**
     * Returns the configured default availability zone. Defaults to {@value DEFAULT_AVAILABILITY_ZONE}.
     *
     * @return the availability zone
     */
    public String getDefaultAvailabilityZone() {
        return getEnvMap().getOrDefault("FLOCI_DEFAULT_AVAILABILITY_ZONE", DEFAULT_AVAILABILITY_ZONE);
    }

    /**
     * Sets the default availability zone for this Floci instance.
     *
     * @param availabilityZone the availability zone (e.g. {@code eu-west-1a})
     * @return this container instance
     */
    public FlociContainer withDefaultAvailabilityZone(String availabilityZone) {
        return withEnv("FLOCI_DEFAULT_AVAILABILITY_ZONE", availabilityZone);
    }

    /**
     * Returns the configured default AWS account ID. Defaults to {@value DEFAULT_ACCOUNT_ID}.
     *
     * @return the account ID
     */
    public String getDefaultAccountId() {
        return getEnvMap().getOrDefault("FLOCI_DEFAULT_ACCOUNT_ID", DEFAULT_ACCOUNT_ID);
    }

    /**
     * Sets the default AWS account ID for this Floci instance.
     *
     * @param accountId the AWS account ID (e.g. {@code 123456789012})
     * @return this container instance
     */
    public FlociContainer withDefaultAccountId(String accountId) {
        return withEnv("FLOCI_DEFAULT_ACCOUNT_ID", accountId);
    }

    /**
     * Sets the log level for this Floci instance. Defaults to {@link Level#WARN}.
     *
     * @param logLevel the log level
     * @return this container instance
     */
    public FlociContainer withLogLevel(Level logLevel) {
        return withEnv("QUARKUS_LOG_CATEGORY__IO_GITHUB_HECTORVENT__LEVEL", logLevel.toString());
    }

    /**
     * Returns the log level configured for this Floci instance. Defaults to {@link Level#WARN}.
     *
     * @return the log level
     */
    public Level getLogLevel() {
        String logLevelStr = getEnvMap().getOrDefault("QUARKUS_LOG_CATEGORY__IO_GITHUB_HECTORVENT__LEVEL", "WARN");
        try {
            return Level.valueOf(logLevelStr);
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid log level '{}' in environment variable, defaulting to WARN", logLevelStr);
            return Level.WARN;
        }
    }

    /**
     * Returns the path, inside the container, of the shared mock-response configuration file used by the
     * fixed-stub AI services (Textract, Comprehend, Rekognition, Translate) to return a caller-configured response
     * instead of their default canned stub.
     *
     * <p>The path is either the one passed to {@link #withAiMockConfigFile(String)} verbatim, or a
     * generated path pointing at the file whose content was passed to {@link #withAiMockConfig(String)}.
     *
     * @return the container path of the AI mock configuration file, or {@link Optional#empty()} if none is configured
     */
    public Optional<String> getAiMockConfigFile() {
        return Optional.ofNullable(aiMockConfigFile);
    }

    /**
     * Returns the raw AI mock configuration file content supplied via {@link #withAiMockConfig(String)},
     * if any. When present, this content is copied into the container at {@link #getAiMockConfigFile()}.
     *
     * @return the AI mock configuration content, or {@link Optional#empty()} if it was not configured by content
     */
    public Optional<String> getAiMockConfig() {
        return Optional.ofNullable(aiMockConfig);
    }

    /**
     * Sets the path, inside the container, of a shared mock-response configuration file that already exists
     * in the container (for example one added through a volume or another {@code withCopy*} call). The
     * fixed-stub AI services (Textract, Comprehend, Rekognition, Translate) use it to return a caller-configured
     * response instead of their default canned stub.
     *
     * <p>Use {@link #withAiMockConfig(String)} instead to hand over just the file content and let
     * {@link FlociContainer} take care of placing the file into the container.
     *
     * <p>Calling this method clears any content previously set via {@link #withAiMockConfig(String)}.
     *
     * @param aiMockConfigFile the container path of the AI mock configuration file
     * @return this container instance
     */
    public FlociContainer withAiMockConfigFile(String aiMockConfigFile) {
        this.aiMockConfigFile = aiMockConfigFile;
        this.aiMockConfig = null;
        return withEnv("FLOCI_AI_MOCK_CONFIG_FILE", aiMockConfigFile);
    }

    /**
     * Sets the content of the shared mock-response configuration file used by the fixed-stub AI services
     * (Textract, Comprehend, Rekognition, Translate) to return a caller-configured response instead of their default
     * canned stub.
     *
     * <p>The content is copied into the container under a generated, randomized path, which is then used
     * as {@link #getAiMockConfigFile()}. Callers therefore do not need to manage any files themselves.
     *
     * <p>Calling this method clears any path previously set via {@link #withAiMockConfigFile(String)}.
     *
     * @param aiMockConfig the AI mock configuration file content
     * @return this container instance
     */
    public FlociContainer withAiMockConfig(String aiMockConfig) {
        this.aiMockConfig = aiMockConfig;
        this.aiMockConfigFile = AI_MOCK_CONFIG_FILE_PREFIX + UUID.randomUUID() + AI_MOCK_CONFIG_FILE_SUFFIX;
        withCopyToContainer(Transferable.of(aiMockConfig), aiMockConfigFile);
        return withEnv("FLOCI_AI_MOCK_CONFIG_FILE", aiMockConfigFile);
    }

    /**
     * Configures a dedicated Docker network for this container that will be used by Floci itself and by all
     * services, that spin up additional containers like RDS, Lambda or ElasticCache.
     *
     * @return this container instance
     */
    public FlociContainer withDedicatedNetwork() {
        String networkName = "floci-network-" + uniqueShortId();
        Network network = Network.builder()
                .createNetworkCmdModifier(cmd -> cmd.withName(networkName))
                .build();
        withNetwork(network);
        return withEnv("FLOCI_SERVICES_DOCKER_NETWORK", networkName);
    }

    /**
     * Returns the name of the dedicated Docker network configured for this container, or {@code null} if no dedicated network is configured.
     *
     * @return the name of the dedicated Docker network, or {@code null} if not configured
     */
    public String getDedicatedNetworkName() {
        return getEnvMap().get("FLOCI_SERVICES_DOCKER_NETWORK");
    }


    /**
     * Disables all services in this Floci container. This is useful for testing scenarios where you want to start the
     * container without any services running and without any ports being exposed (e.g. to improve startup performance)
     *
     * @return this container instance
     */
    public FlociContainer disableAllServices() {
        serviceConfigAccessors.forEach(ServiceConfigAccessor::disable);
        configureExposedPorts();
        configureEnvVars();
        configureFileMounts();
        return this;
    }

    /**
     * Overrides whether the host Docker socket is mounted into the container, bypassing auto-detection.
     *
     * <p>By default (this method never called), the socket is mounted only if at least one currently
     * enabled service actually needs it (e.g. RDS, Lambda, ElastiCache — see
     * {@link io.floci.testcontainers.config.services.AbstractServiceConfig#requiresDockerSocket()}).
     * Calling this method overrides that auto-detection entirely, regardless of which services are
     * enabled:
     *
     * <ul>
     *     <li>{@code withDockerSocket(false)} — never mount the socket. Useful on hosts where mounting
     *     it is broken or undesired (e.g. rootless Podman with SELinux, see
     *     <a href="https://github.com/floci-io/testcontainers-floci/issues/223">#223</a>) and no
     *     Docker-backed service is actually required.</li>
     *     <li>{@code withDockerSocket(true)} — always mount the socket, even if no currently enabled
     *     service is detected as needing it.</li>
     * </ul>
     *
     * @param enabled {@code true} to always mount the Docker socket, {@code false} to never mount it
     * @return this container instance
     */
    public FlociContainer withDockerSocket(boolean enabled) {
        this.dockerSocketOverride = enabled;
        return this;
    }

    /**
     * Returns the TLS configuration.
     *
     * @return the TLS configuration
     */
    public TlsConfig getTlsConfig() {
        return tlsConfig;
    }

    /**
     * Configures TLS/HTTPS for the Floci server.
     *
     * <p>By default, a server certificate issued by Floci's local root CA is auto-generated; clients
     * trust that CA (served at {@code GET /_floci/ca.pem}), not the leaf. To use a custom certificate,
     * provide paths to the PEM certificate and private key files:
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withTlsConfig(c -> c.enabled(true).certPath("/certs/server.crt").keyPath("/certs/server.key"));
     * }</pre>
     *
     * <p>To enable TLS with an auto-generated certificate:
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withTlsConfig(c -> c.enabled(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link TlsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withTlsConfig(Consumer<TlsConfig.Builder> configurer) {
        TlsConfig.Builder builder = tlsConfig.toBuilder();
        configurer.accept(builder);
        this.tlsConfig = builder.build();
        // Some service ports and env vars (e.g. IoT's MQTT over TLS listener) only apply while TLS is enabled
        configureExposedPorts();
        configureEnvVars();
        return this;
    }

    /**
     * Returns the storage configuration.
     *
     * @return the storage configuration
     */
    public StorageConfig getStorageConfig() {
        return storageConfig;
    }

    /**
     * Configures storage-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withStorageConfig(c -> c.pruneVolumesOnDelete(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link StorageConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withStorageConfig(Consumer<StorageConfig.Builder> configurer) {
        StorageConfig.Builder builder = storageConfig.toBuilder();
        configurer.accept(builder);
        this.storageConfig = builder.build();
        storageConfig.getHostPersistentPath().ifPresent(path ->
                withFileSystemBind(path.toString(), "/app/data", BindMode.READ_WRITE));
        storageConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Returns the current DuckDB configuration. Defaults to the default image and no custom URL.
     *
     * @return the DuckDB configuration
     */
    public DuckDbConfig getDuckDbConfig() {
        return duckDbConfig;
    }

    /**
     * Configures DuckDB-specific settings such as custom URL or default image.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withDuckDbConfig(c -> c
     *         .url("http://duckdb:8080")
     *         .defaultImage("floci/floci-duck:1.5.18"));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link DuckDbConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withDuckDbConfig(Consumer<DuckDbConfig.Builder> configurer) {
        DuckDbConfig.Builder builder = duckDbConfig.toBuilder();
        configurer.accept(builder);
        this.duckDbConfig = builder.build();
        duckDbConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Returns the current security configuration. Defaults to CORS headers enabled and no extra CORS lists.
     *
     * @return the security configuration
     */
    public SecurityConfig getSecurityConfig() {
        return securityConfig;
    }

    /**
     * Configures security settings such as CORS allowed origins, headers, and expose headers, whether JWT
     * issuers may live on private addresses, and whether Floci may listen outside loopback.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withSecurityConfig(c -> c
     *         .extraCorsAllowedOrigins(List.of("https://example.com"))
     *         .disableCorsHeaders(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link SecurityConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withSecurityConfig(Consumer<SecurityConfig.Builder> configurer) {
        SecurityConfig.Builder builder = securityConfig.toBuilder();
        configurer.accept(builder);
        this.securityConfig = builder.build();
        securityConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Returns the current protocols configuration.
     *
     * @return the protocols configuration
     */
    public ProtocolsConfig getProtocolsConfig() {
        return protocolsConfig;
    }

    /**
     * Configures protocol-related settings such as strict RPC protocol claiming.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withProtocolsConfig(c -> c.strictClaiming(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ProtocolsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withProtocolsConfig(Consumer<ProtocolsConfig.Builder> configurer) {
        ProtocolsConfig.Builder builder = protocolsConfig.toBuilder();
        configurer.accept(builder);
        this.protocolsConfig = builder.build();
        protocolsConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Returns the current auth configuration.
     *
     * @return the auth configuration
     */
    public AuthConfig getAuthConfig() {
        return authConfig;
    }

    /**
     * Configures authentication-related settings such as SigV4 signature validation.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withAuthConfig(c -> c.validateSignatures(true));
     * }</pre>
     *
     * @param configurer a consumer that receives an {@link AuthConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withAuthConfig(Consumer<AuthConfig.Builder> configurer) {
        AuthConfig.Builder builder = authConfig.toBuilder();
        configurer.accept(builder);
        this.authConfig = builder.build();
        authConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Returns the current init hooks configuration.
     *
     * @return the init hooks configuration
     */
    public InitHooksConfig getInitHooksConfig() {
        return initHooksConfig;
    }

    /**
     * Configures lifecycle init hook settings such as the shell executable and timeouts.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withInitHooksConfig(c -> c.timeoutSeconds(60));
     * }</pre>
     *
     * @param configurer a consumer that receives an {@link InitHooksConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withInitHooksConfig(Consumer<InitHooksConfig.Builder> configurer) {
        InitHooksConfig.Builder builder = initHooksConfig.toBuilder();
        configurer.accept(builder);
        this.initHooksConfig = builder.build();
        initHooksConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Returns the current partitions configuration. Defaults to deriving the AWS partition from the
     * default region, serving every enabled service in every partition and refusing unknown regions.
     *
     * @return the partitions configuration
     */
    public PartitionsConfig getPartitionsConfig() {
        return partitionsConfig;
    }

    /**
     * Configures which AWS partition Floci serves and how strictly requests are checked against it.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withRegion("cn-north-1")
     *     .withPartitionsConfig(c -> c.id("aws-cn").strict(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link PartitionsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withPartitionsConfig(Consumer<PartitionsConfig.Builder> configurer) {
        PartitionsConfig.Builder builder = partitionsConfig.toBuilder();
        configurer.accept(builder);
        this.partitionsConfig = builder.build();
        partitionsConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Returns the current network configuration. Defaults to security-group enforcement disabled.
     *
     * @return the network configuration
     */
    public NetworkConfig getNetworkConfig() {
        return networkConfig;
    }

    /**
     * Configures network settings such as security-group enforcement for Docker-backed EC2 instances and
     * ECS {@code awsvpc} tasks.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withNetworkConfig(c -> c.securityGroupEnforcementEnabled(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link NetworkConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withNetworkConfig(Consumer<NetworkConfig.Builder> configurer) {
        NetworkConfig.Builder builder = networkConfig.toBuilder();
        configurer.accept(builder);
        this.networkConfig = builder.build();
        networkConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * ACM-specific settings such as certificate validation timing
     *
     * @return the ACM configuration
     */
    public AcmConfig getAcmConfig() {
        return acmConfig;
    }

    /**
     * Configures acm-specific settings such as certificate validation timing.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withAcmConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link AcmConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withAcmConfig(Consumer<AcmConfig.Builder> configurer) {
        AcmConfig.Builder builder = acmConfig.toBuilder();
        configurer.accept(builder);
        this.acmConfig = builder.build();
        acmConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * API Gateway-specific settings
     *
     * @return the API Gateway configuration
     */
    public ApiGatewayConfig getApiGatewayConfig() {
        return apiGatewayConfig;
    }

    /**
     * Configures api gateway-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withApiGatewayConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ApiGatewayConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withApiGatewayConfig(Consumer<ApiGatewayConfig.Builder> configurer) {
        ApiGatewayConfig.Builder builder = apiGatewayConfig.toBuilder();
        configurer.accept(builder);
        this.apiGatewayConfig = builder.build();
        apiGatewayConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * API Gateway V2-specific settings
     *
     * @return the API Gateway V2 configuration
     */
    public ApiGatewayV2Config getApiGatewayV2Config() {
        return apiGatewayV2Config;
    }

    /**
     * Configures api gateway v2-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withApiGatewayV2Config(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ApiGatewayV2Config.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withApiGatewayV2Config(Consumer<ApiGatewayV2Config.Builder> configurer) {
        ApiGatewayV2Config.Builder builder = apiGatewayV2Config.toBuilder();
        configurer.accept(builder);
        this.apiGatewayV2Config = builder.build();
        apiGatewayV2Config.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * AppConfig-specific settings
     *
     * @return the AppConfig configuration
     */
    public AppConfigConfig getAppConfigConfig() {
        return appConfigConfig;
    }

    /**
     * Configures appconfig-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withAppConfigConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link AppConfigConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withAppConfigConfig(Consumer<AppConfigConfig.Builder> configurer) {
        AppConfigConfig.Builder builder = appConfigConfig.toBuilder();
        configurer.accept(builder);
        this.appConfigConfig = builder.build();
        appConfigConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * AppConfig Data-specific settings
     *
     * @return the AppConfig Data configuration
     */
    public AppConfigDataConfig getAppConfigDataConfig() {
        return appConfigDataConfig;
    }

    /**
     * Configures appconfig data-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withAppConfigDataConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link AppConfigDataConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withAppConfigDataConfig(Consumer<AppConfigDataConfig.Builder> configurer) {
        AppConfigDataConfig.Builder builder = appConfigDataConfig.toBuilder();
        configurer.accept(builder);
        this.appConfigDataConfig = builder.build();
        appConfigDataConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * AppSync-specific settings.
     *
     * @return the AppSync configuration
     */
    public AppSyncConfig getAppSyncConfig() {
        return appSyncConfig;
    }

    /**
     * Configures AppSync-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withAppSyncConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link AppSyncConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withAppSyncConfig(Consumer<AppSyncConfig.Builder> configurer) {
        AppSyncConfig.Builder builder = appSyncConfig.toBuilder();
        configurer.accept(builder);
        this.appSyncConfig = builder.build();
        appSyncConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * CloudFormation-specific settings
     *
     * @return the CloudFormation configuration
     */
    public CloudFormationConfig getCloudFormationConfig() {
        return cloudFormationConfig;
    }

    /**
     * Configures cloudformation-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withCloudFormationConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link CloudFormationConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withCloudFormationConfig(Consumer<CloudFormationConfig.Builder> configurer) {
        CloudFormationConfig.Builder builder = cloudFormationConfig.toBuilder();
        configurer.accept(builder);
        this.cloudFormationConfig = builder.build();
        cloudFormationConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * CloudFront-specific settings such as domain suffix
     *
     * @return the CloudFront configuration
     */
    public CloudFrontConfig getCloudFrontConfig() {
        return cloudFrontConfig;
    }

    /**
     * Configures cloudfront-specific settings such as domain suffix.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withCloudFrontConfig(c -> c.domainSuffix("example.net"));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link CloudFrontConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withCloudFrontConfig(Consumer<CloudFrontConfig.Builder> configurer) {
        CloudFrontConfig.Builder builder = cloudFrontConfig.toBuilder();
        configurer.accept(builder);
        this.cloudFrontConfig = builder.build();
        cloudFrontConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * CloudMap-specific settings such as operation completion delay.
     *
     * @return the CloudMap configuration
     */
    public CloudMapConfig getCloudMapConfig() {
        return cloudMapConfig;
    }

    /**
     * Configures CloudMap-specific settings such as operation completion delay.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withCloudMapConfig(c -> c.operationCompletionDelaySeconds(5));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link CloudMapConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withCloudMapConfig(Consumer<CloudMapConfig.Builder> configurer) {
        CloudMapConfig.Builder builder = cloudMapConfig.toBuilder();
        configurer.accept(builder);
        this.cloudMapConfig = builder.build();
        cloudMapConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * CloudWatch Logs-specific settings such as query event limits
     *
     * @return the CloudWatch Logs configuration
     */
    public CloudWatchLogsConfig getCloudWatchLogsConfig() {
        return cloudWatchLogsConfig;
    }

    /**
     * Configures cloudwatch logs-specific settings such as query event limits.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withCloudWatchLogsConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link CloudWatchLogsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withCloudWatchLogsConfig(Consumer<CloudWatchLogsConfig.Builder> configurer) {
        CloudWatchLogsConfig.Builder builder = cloudWatchLogsConfig.toBuilder();
        configurer.accept(builder);
        this.cloudWatchLogsConfig = builder.build();
        cloudWatchLogsConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * CloudWatch Metrics-specific settings
     *
     * @return the CloudWatch Metrics configuration
     */
    public CloudWatchMetricsConfig getCloudWatchMetricsConfig() {
        return cloudWatchMetricsConfig;
    }

    /**
     * Configures cloudwatch metrics-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withCloudWatchMetricsConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link CloudWatchMetricsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withCloudWatchMetricsConfig(Consumer<CloudWatchMetricsConfig.Builder> configurer) {
        CloudWatchMetricsConfig.Builder builder = cloudWatchMetricsConfig.toBuilder();
        configurer.accept(builder);
        this.cloudWatchMetricsConfig = builder.build();
        cloudWatchMetricsConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Cognito-specific settings
     *
     * @return the Cognito configuration
     */
    public CognitoConfig getCognitoConfig() {
        return cognitoConfig;
    }

    /**
     * Configures cognito-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withCognitoConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link CognitoConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withCognitoConfig(Consumer<CognitoConfig.Builder> configurer) {
        CognitoConfig.Builder builder = cognitoConfig.toBuilder();
        configurer.accept(builder);
        this.cognitoConfig = builder.build();
        cognitoConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * AWS Config-specific settings
     *
     * @return the AWS Config configuration
     */
    public ConfigServiceConfig getConfigServiceConfig() {
        return configServiceConfig;
    }

    /**
     * Configures AWS Config-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withConfigServiceConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ConfigServiceConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withConfigServiceConfig(Consumer<ConfigServiceConfig.Builder> configurer) {
        ConfigServiceConfig.Builder builder = configServiceConfig.toBuilder();
        configurer.accept(builder);
        this.configServiceConfig = builder.build();
        configServiceConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * DynamoDB-specific settings
     *
     * @return the DynamoDB configuration
     */
    public DynamoDbConfig getDynamoDbConfig() {
        return dynamoDbConfig;
    }

    /**
     * Configures dynamodb-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withDynamoDbConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link DynamoDbConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withDynamoDbConfig(Consumer<DynamoDbConfig.Builder> configurer) {
        DynamoDbConfig.Builder builder = dynamoDbConfig.toBuilder();
        configurer.accept(builder);
        this.dynamoDbConfig = builder.build();
        dynamoDbConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * EC2-specific settings
     *
     * @return the EC2 configuration
     */
    public Ec2Config getEc2Config() {
        return ec2Config;
    }

    /**
     * Configures ec2-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withEc2Config(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link Ec2Config.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withEc2Config(Consumer<Ec2Config.Builder> configurer) {
        Ec2Config.Builder builder = ec2Config.toBuilder();
        configurer.accept(builder);
        this.ec2Config = builder.build();
        configureExposedPorts();
        ec2Config.applyEnvVarsToContainer(this);
        ec2Config.applyFileMountsToContainer(this);
        return this;
    }

    /**
     * ECR-specific settings such as registry ports and TLS configuration
     *
     * @return the ECR configuration
     */
    public EcrConfig getEcrConfig() {
        return ecrConfig;
    }

    /**
     * Configures ECR-specific settings such as registry ports and TLS configuration.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withEcrConfig(c -> c
     *         .registryPortRange(5000, 100)
     *         .registryImage("registry:2"));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link EcrConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withEcrConfig(Consumer<EcrConfig.Builder> configurer) {
        EcrConfig.Builder builder = ecrConfig.toBuilder();
        configurer.accept(builder);
        this.ecrConfig = builder.build();
        configureExposedPorts();
        ecrConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * ECS-specific settings such as mock mode and default task resources
     *
     * @return the ECS configuration
     */
    public EcsConfig getEcsConfig() {
        return ecsConfig;
    }

    /**
     * Configures ECS-specific settings such as mock mode and default task resources.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withEcsConfig(c -> c
     *         .mock(true)
     *         .defaultMemoryMb(1024));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link EcsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withEcsConfig(Consumer<EcsConfig.Builder> configurer) {
        EcsConfig.Builder builder = ecsConfig.toBuilder();
        configurer.accept(builder);
        this.ecsConfig = builder.build();
        ecsConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * ElastiCache-specific settings such as proxy ports and default image
     *
     * @return the ElastiCache configuration
     */
    public ElastiCacheConfig getElastiCacheConfig() {
        return elastiCacheConfig;
    }

    /**
     * Configures ElastiCache-specific settings such as proxy ports and default image.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withElastiCacheConfig(c -> c
     *         .proxyPortRange(6379, 21)
     *         .defaultImage("valkey/valkey:8"));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ElastiCacheConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withElastiCacheConfig(Consumer<ElastiCacheConfig.Builder> configurer) {
        ElastiCacheConfig.Builder builder = elastiCacheConfig.toBuilder();
        configurer.accept(builder);
        this.elastiCacheConfig = builder.build();
        configureExposedPorts();
        elastiCacheConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * EventBridge-specific settings
     *
     * @return the EventBridge configuration
     */
    public EventBridgeConfig getEventBridgeConfig() {
        return eventBridgeConfig;
    }

    /**
     * Configures eventbridge-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withEventBridgeConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link EventBridgeConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withEventBridgeConfig(Consumer<EventBridgeConfig.Builder> configurer) {
        EventBridgeConfig.Builder builder = eventBridgeConfig.toBuilder();
        configurer.accept(builder);
        this.eventBridgeConfig = builder.build();
        eventBridgeConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * IAM-specific settings
     *
     * @return the IAM configuration
     */
    public IamConfig getIamConfig() {
        return iamConfig;
    }

    /**
     * Configures iam-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withIamConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link IamConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withIamConfig(Consumer<IamConfig.Builder> configurer) {
        IamConfig.Builder builder = iamConfig.toBuilder();
        configurer.accept(builder);
        this.iamConfig = builder.build();
        iamConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Kinesis-specific settings
     *
     * @return the Kinesis configuration
     */
    public KinesisConfig getKinesisConfig() {
        return kinesisConfig;
    }

    /**
     * Configures kinesis-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withKinesisConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link KinesisConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withKinesisConfig(Consumer<KinesisConfig.Builder> configurer) {
        KinesisConfig.Builder builder = kinesisConfig.toBuilder();
        configurer.accept(builder);
        this.kinesisConfig = builder.build();
        kinesisConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * KMS-specific settings
     *
     * @return the KMS configuration
     */
    public KmsConfig getKmsConfig() {
        return kmsConfig;
    }

    /**
     * Configures kms-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withKmsConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link KmsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withKmsConfig(Consumer<KmsConfig.Builder> configurer) {
        KmsConfig.Builder builder = kmsConfig.toBuilder();
        configurer.accept(builder);
        this.kmsConfig = builder.build();
        kmsConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Lambda-specific settings such as the Runtime API port range
     *
     * @return the Lambda configuration
     */
    public LambdaConfig getLambdaConfig() {
        return lambdaConfig;
    }

    /**
     * Configures Lambda-specific settings such as the Runtime API port range.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withLambdaConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link LambdaConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withLambdaConfig(Consumer<LambdaConfig.Builder> configurer) {
        LambdaConfig.Builder builder = lambdaConfig.toBuilder();
        configurer.accept(builder);
        this.lambdaConfig = builder.build();
        configureExposedPorts();
        lambdaConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * OpenSearch-specific settings such as mode, proxy ports and default image
     *
     * @return the OpenSearch configuration
     */
    public OpenSearchConfig getOpenSearchConfig() {
        return openSearchConfig;
    }

    /**
     * Configures OpenSearch-specific settings such as mode, proxy ports and default image.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withOpenSearchConfig(c -> c
     *         .mock(true)
     *         .proxyPortRange(9400, 100));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link OpenSearchConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withOpenSearchConfig(Consumer<OpenSearchConfig.Builder> configurer) {
        OpenSearchConfig.Builder builder = openSearchConfig.toBuilder();
        configurer.accept(builder);
        this.openSearchConfig = builder.build();
        openSearchConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * RDS-specific settings such as proxy ports and default database images.
     *
     * @return the RDS configuration
     */
    public RdsConfig getRdsConfig() {
        return rdsConfig;
    }

    /**
     * Configures RDS-specific settings such as proxy ports and default database images.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withRdsConfig(c -> c
     *         .proxyPortRange(7000, 7099)
     *         .defaultPostgresImage("postgres:16-alpine"));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link RdsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withRdsConfig(Consumer<RdsConfig.Builder> configurer) {
        RdsConfig.Builder builder = rdsConfig.toBuilder();
        configurer.accept(builder);
        this.rdsConfig = builder.build();
        configureExposedPorts();
        rdsConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * S3-specific settings such as presigned URL expiry
     *
     * @return the S3 configuration
     */
    public S3Config getS3Config() {
        return s3Config;
    }

    /**
     * Configures s3-specific settings such as presigned url expiry.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withS3Config(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link S3Config.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withS3Config(Consumer<S3Config.Builder> configurer) {
        S3Config.Builder builder = s3Config.toBuilder();
        configurer.accept(builder);
        this.s3Config = builder.build();
        s3Config.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Scheduler-specific settings
     *
     * @return the Scheduler configuration
     */
    public SchedulerConfig getSchedulerConfig() {
        return schedulerConfig;
    }

    /**
     * Configures scheduler-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withSchedulerConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link SchedulerConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withSchedulerConfig(Consumer<SchedulerConfig.Builder> configurer) {
        SchedulerConfig.Builder builder = schedulerConfig.toBuilder();
        configurer.accept(builder);
        this.schedulerConfig = builder.build();
        schedulerConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Secrets Manager-specific settings such as recovery window
     *
     * @return the Secrets Manager configuration
     */
    public SecretsManagerConfig getSecretsManagerConfig() {
        return secretsManagerConfig;
    }

    /**
     * Configures secrets manager-specific settings such as recovery window.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withSecretsManagerConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link SecretsManagerConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withSecretsManagerConfig(Consumer<SecretsManagerConfig.Builder> configurer) {
        SecretsManagerConfig.Builder builder = secretsManagerConfig.toBuilder();
        configurer.accept(builder);
        this.secretsManagerConfig = builder.build();
        secretsManagerConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * SES-specific settings
     *
     * @return the SES configuration
     */
    public SesConfig getSesConfig() {
        return sesConfig;
    }

    /**
     * Configures ses-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withSesConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link SesConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withSesConfig(Consumer<SesConfig.Builder> configurer) {
        SesConfig.Builder builder = sesConfig.toBuilder();
        configurer.accept(builder);
        this.sesConfig = builder.build();
        sesConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * SNS-specific settings
     *
     * @return the SNS configuration
     */
    public SnsConfig getSnsConfig() {
        return snsConfig;
    }

    /**
     * Configures sns-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withSnsConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link SnsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withSnsConfig(Consumer<SnsConfig.Builder> configurer) {
        SnsConfig.Builder builder = snsConfig.toBuilder();
        configurer.accept(builder);
        this.snsConfig = builder.build();
        snsConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * SQS-specific settings such as visibility timeout and message size limits
     *
     * @return the SQS configuration
     */
    public SqsConfig getSqsConfig() {
        return sqsConfig;
    }

    /**
     * Configures sqs-specific settings such as visibility timeout and message size limits.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withSqsConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link SqsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withSqsConfig(Consumer<SqsConfig.Builder> configurer) {
        SqsConfig.Builder builder = sqsConfig.toBuilder();
        configurer.accept(builder);
        this.sqsConfig = builder.build();
        sqsConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * SSM-specific settings such as parameter history limits
     *
     * @return the SSM configuration
     */
    public SsmConfig getSsmConfig() {
        return ssmConfig;
    }

    /**
     * Configures ssm-specific settings such as parameter history limits.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withSsmConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link SsmConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withSsmConfig(Consumer<SsmConfig.Builder> configurer) {
        SsmConfig.Builder builder = ssmConfig.toBuilder();
        configurer.accept(builder);
        this.ssmConfig = builder.build();
        ssmConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Step Functions-specific settings
     *
     * @return the Step Functions configuration
     */
    public StepFunctionsConfig getStepFunctionsConfig() {
        return stepFunctionsConfig;
    }

    /**
     * Configures step functions-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withStepFunctionsConfig(c -> c...);
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link StepFunctionsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withStepFunctionsConfig(Consumer<StepFunctionsConfig.Builder> configurer) {
        StepFunctionsConfig.Builder builder = stepFunctionsConfig.toBuilder();
        configurer.accept(builder);
        this.stepFunctionsConfig = builder.build();
        stepFunctionsConfig.applyEnvVarsToContainer(this);
        stepFunctionsConfig.applyFileMountsToContainer(this);
        return this;
    }

    /**
     * MSK-specific settings such as mock mode and default image.
     *
     * @return the MSK configuration
     */
    public MskConfig getMskConfig() {
        return mskConfig;
    }

    /**
     * Configures MSK-specific settings such as mock mode and default image.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withMskConfig(c -> c
     *         .mock(true)
     *         .defaultImage("redpandadata/redpanda:v24")
     *         .kafkaHostPortRange(9300, 10));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link MskConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withMskConfig(Consumer<MskConfig.Builder> configurer) {
        MskConfig.Builder builder = mskConfig.toBuilder();
        configurer.accept(builder);
        this.mskConfig = builder.build();
        configureExposedPorts();
        mskConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Firehose-specific settings.
     *
     * @return the Firehose configuration
     */
    public FirehoseConfig getFirehoseConfig() {
        return firehoseConfig;
    }

    /**
     * Configures firehose-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withFirehoseConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link FirehoseConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withFirehoseConfig(Consumer<FirehoseConfig.Builder> configurer) {
        FirehoseConfig.Builder builder = firehoseConfig.toBuilder();
        configurer.accept(builder);
        this.firehoseConfig = builder.build();
        firehoseConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Athena-specific settings.
     *
     * @return the Athena configuration
     */
    public AthenaConfig getAthenaConfig() {
        return athenaConfig;
    }

    /**
     * Configures athena-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withAthenaConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link AthenaConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withAthenaConfig(Consumer<AthenaConfig.Builder> configurer) {
        AthenaConfig.Builder builder = athenaConfig.toBuilder();
        configurer.accept(builder);
        this.athenaConfig = builder.build();
        athenaConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Glue-specific settings.
     *
     * @return the Glue configuration
     */
    public GlueConfig getGlueConfig() {
        return glueConfig;
    }

    /**
     * Configures glue-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withGlueConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link GlueConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withGlueConfig(Consumer<GlueConfig.Builder> configurer) {
        GlueConfig.Builder builder = glueConfig.toBuilder();
        configurer.accept(builder);
        this.glueConfig = builder.build();
        glueConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Resource Groups Tagging-specific settings.
     *
     * @return the Resource Groups Tagging configuration
     */
    public ResourceGroupsTaggingConfig getResourceGroupsTaggingConfig() {
        return resourceGroupsTaggingConfig;
    }

    /**
     * Configures resource groups tagging-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withResourceGroupsTaggingConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ResourceGroupsTaggingConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withResourceGroupsTaggingConfig(Consumer<ResourceGroupsTaggingConfig.Builder> configurer) {
        ResourceGroupsTaggingConfig.Builder builder = resourceGroupsTaggingConfig.toBuilder();
        configurer.accept(builder);
        this.resourceGroupsTaggingConfig = builder.build();
        resourceGroupsTaggingConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Bedrock AgentCore-specific settings.
     *
     * @return the Bedrock AgentCore configuration
     */
    public BedrockAgentCoreConfig getBedrockAgentCoreConfig() {
        return bedrockAgentCoreConfig;
    }

    /**
     * Configures Bedrock AgentCore-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withBedrockAgentCoreConfig(c -> c.validateRuntimeExists(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link BedrockAgentCoreConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withBedrockAgentCoreConfig(Consumer<BedrockAgentCoreConfig.Builder> configurer) {
        BedrockAgentCoreConfig.Builder builder = bedrockAgentCoreConfig.toBuilder();
        configurer.accept(builder);
        this.bedrockAgentCoreConfig = builder.build();
        bedrockAgentCoreConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Bedrock AgentCore Control-specific settings.
     *
     * @return the Bedrock AgentCore Control configuration
     */
    public BedrockAgentCoreControlConfig getBedrockAgentCoreControlConfig() {
        return bedrockAgentCoreControlConfig;
    }

    /**
     * Configures Bedrock AgentCore Control-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withBedrockAgentCoreControlConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link BedrockAgentCoreControlConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withBedrockAgentCoreControlConfig(Consumer<BedrockAgentCoreControlConfig.Builder> configurer) {
        BedrockAgentCoreControlConfig.Builder builder = bedrockAgentCoreControlConfig.toBuilder();
        configurer.accept(builder);
        this.bedrockAgentCoreControlConfig = builder.build();
        bedrockAgentCoreControlConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Bedrock Runtime-specific settings.
     *
     * @return the Bedrock Runtime configuration
     */
    public BedrockRuntimeConfig getBedrockRuntimeConfig() {
        return bedrockRuntimeConfig;
    }

    /**
     * Configures bedrock runtime-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withBedrockRuntimeConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link BedrockRuntimeConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withBedrockRuntimeConfig(Consumer<BedrockRuntimeConfig.Builder> configurer) {
        BedrockRuntimeConfig.Builder builder = bedrockRuntimeConfig.toBuilder();
        configurer.accept(builder);
        this.bedrockRuntimeConfig = builder.build();
        bedrockRuntimeConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Pipes-specific settings.
     *
     * @return the Pipes configuration
     */
    public PipesConfig getPipesConfig() {
        return pipesConfig;
    }

    /**
     * Configures pipes-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withPipesConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link PipesConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withPipesConfig(Consumer<PipesConfig.Builder> configurer) {
        PipesConfig.Builder builder = pipesConfig.toBuilder();
        configurer.accept(builder);
        this.pipesConfig = builder.build();
        pipesConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * EKS-specific settings such as mock mode, provider, API server ports and default image.
     *
     * @return the EKS configuration
     */
    public EksConfig getEksConfig() {
        return eksConfig;
    }

    /**
     * Configures EKS-specific settings such as mock mode, provider, API server ports and default image.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withEksConfig(c -> c
     *         .mock(true)
     *         .apiServerPortRange(6500, 100));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link EksConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withEksConfig(Consumer<EksConfig.Builder> configurer) {
        EksConfig.Builder builder = eksConfig.toBuilder();
        configurer.accept(builder);
        this.eksConfig = builder.build();
        configureExposedPorts();
        eksConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * CodeBuild-specific settings
     *
     * @return the CodeBuild configuration
     */
    public CodeBuildConfig getCodeBuildConfig() {
        return codeBuildConfig;
    }

    /**
     * Configures CodeBuild-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withCodeBuildConfig(c -> c.enabled(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link CodeBuildConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withCodeBuildConfig(Consumer<CodeBuildConfig.Builder> configurer) {
        CodeBuildConfig.Builder builder = codeBuildConfig.toBuilder();
        configurer.accept(builder);
        this.codeBuildConfig = builder.build();
        codeBuildConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * CodeDeploy-specific settings
     *
     * @return the CodeDeploy configuration
     */
    public CodeDeployConfig getCodeDeployConfig() {
        return codeDeployConfig;
    }

    /**
     * Configures CodeDeploy-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withCodeDeployConfig(c -> c.enabled(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link CodeDeployConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withCodeDeployConfig(Consumer<CodeDeployConfig.Builder> configurer) {
        CodeDeployConfig.Builder builder = codeDeployConfig.toBuilder();
        configurer.accept(builder);
        this.codeDeployConfig = builder.build();
        codeDeployConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * ELBv2-specific settings
     *
     * @return the ELBv2 configuration
     */
    public ElbV2Config getElbV2Config() {
        return elbV2Config;
    }

    /**
     * Configures ELBv2-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withElbV2Config(c -> c.enabled(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ElbV2Config.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withElbV2Config(Consumer<ElbV2Config.Builder> configurer) {
        ElbV2Config.Builder builder = elbV2Config.toBuilder();
        configurer.accept(builder);
        this.elbV2Config = builder.build();
        configureExposedPorts();
        elbV2Config.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Backup-specific settings such as job completion delay.
     *
     * @return the Backup configuration
     */
    public BackupConfig getBackupConfig() {
        return backupConfig;
    }

    /**
     * Configures Backup-specific settings such as job completion delay.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withBackupConfig(c -> c.jobCompletionDelaySeconds(5));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link BackupConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withBackupConfig(Consumer<BackupConfig.Builder> configurer) {
        BackupConfig.Builder builder = backupConfig.toBuilder();
        configurer.accept(builder);
        this.backupConfig = builder.build();
        backupConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Transfer Family-specific settings.
     *
     * @return the Transfer Family configuration
     */
    public TransferFamilyConfig getTransferFamilyConfig() {
        return transferFamilyConfig;
    }

    /**
     * Configures Transfer Family-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withTransferConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link TransferFamilyConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withTransferFamilyConfig(Consumer<TransferFamilyConfig.Builder> configurer) {
        TransferFamilyConfig.Builder builder = transferFamilyConfig.toBuilder();
        configurer.accept(builder);
        this.transferFamilyConfig = builder.build();
        transferFamilyConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Route 53-specific settings such as default nameservers.
     *
     * @return the Route 53 configuration
     */
    public Route53Config getRoute53Config() {
        return route53Config;
    }

    /**
     * Configures Route 53-specific settings such as default nameservers.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withRoute53Config(c -> c.defaultNameserver1("ns1.example.com"));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link Route53Config.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withRoute53Config(Consumer<Route53Config.Builder> configurer) {
        Route53Config.Builder builder = route53Config.toBuilder();
        configurer.accept(builder);
        this.route53Config = builder.build();
        route53Config.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Textract-specific settings.
     *
     * @return the Textract configuration
     */
    public TextractConfig getTextractConfig() {
        return textractConfig;
    }

    /**
     * Configures Textract-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withTextractConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link TextractConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withTextractConfig(Consumer<TextractConfig.Builder> configurer) {
        TextractConfig.Builder builder = textractConfig.toBuilder();
        configurer.accept(builder);
        this.textractConfig = builder.build();
        textractConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Pricing-specific settings such as an optional snapshot path override.
     *
     * @return the Pricing configuration
     */
    public PricingConfig getPricingConfig() {
        return pricingConfig;
    }

    /**
     * Configures Pricing-specific settings such as an optional snapshot path override.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withPricingConfig(c -> c.snapshotPath("/data/pricing"));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link PricingConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withPricingConfig(Consumer<PricingConfig.Builder> configurer) {
        PricingConfig.Builder builder = pricingConfig.toBuilder();
        configurer.accept(builder);
        this.pricingConfig = builder.build();
        pricingConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Neptune-specific settings such as proxy ports and default image.
     *
     * @return the Neptune configuration
     */
    public NeptuneConfig getNeptuneConfig() {
        return neptuneConfig;
    }

    /**
     * Configures Neptune-specific settings such as proxy ports and default image.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withNeptuneConfig(c -> c
     *         .proxyPortRange(8182, 8282)
     *         .defaultImage("tinkerpop/gremlin-server:3.7.3"));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link NeptuneConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withNeptuneConfig(Consumer<NeptuneConfig.Builder> configurer) {
        NeptuneConfig.Builder builder = neptuneConfig.toBuilder();
        configurer.accept(builder);
        this.neptuneConfig = builder.build();
        configureExposedPorts();
        neptuneConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Cost Explorer-specific settings such as the synthetic monthly credit.
     *
     * @return the Cost Explorer configuration
     */
    public CostExplorerConfig getCostExplorerConfig() {
        return costExplorerConfig;
    }

    /**
     * Configures Cost Explorer-specific settings such as the synthetic monthly credit.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withCostExplorerConfig(c -> c.creditUsdMonthly(100.0));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link CostExplorerConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withCostExplorerConfig(Consumer<CostExplorerConfig.Builder> configurer) {
        CostExplorerConfig.Builder builder = costExplorerConfig.toBuilder();
        configurer.accept(builder);
        this.costExplorerConfig = builder.build();
        costExplorerConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * CUR (Cost and Usage Reports)-specific settings such as emit mode and staging bucket.
     *
     * @return the CUR configuration
     */
    public CurConfig getCurConfig() {
        return curConfig;
    }

    /**
     * Configures CUR (Cost and Usage Reports)-specific settings such as emit mode and staging bucket.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withCurConfig(c -> c.emitMode("daily").stagingBucket("my-bucket"));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link CurConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withCurConfig(Consumer<CurConfig.Builder> configurer) {
        CurConfig.Builder builder = curConfig.toBuilder();
        configurer.accept(builder);
        this.curConfig = builder.build();
        curConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * BCM Data Exports-specific settings such as emit mode.
     *
     * @return the BCM Data Exports configuration
     */
    public BcmDataExportsConfig getBcmDataExportsConfig() {
        return bcmDataExportsConfig;
    }

    /**
     * Configures BCM Data Exports-specific settings such as emit mode.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withBcmDataExportsConfig(c -> c.emitMode("daily"));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link BcmDataExportsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withBcmDataExportsConfig(Consumer<BcmDataExportsConfig.Builder> configurer) {
        BcmDataExportsConfig.Builder builder = bcmDataExportsConfig.toBuilder();
        configurer.accept(builder);
        this.bcmDataExportsConfig = builder.build();
        bcmDataExportsConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * CloudTrail-specific settings.
     *
     * @return the CloudTrail configuration
     */
    public CloudTrailConfig getCloudTrailConfig() {
        return cloudTrailConfig;
    }

    /**
     * Configures CloudTrail-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withCloudTrailConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link CloudTrailConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withCloudTrailConfig(Consumer<CloudTrailConfig.Builder> configurer) {
        CloudTrailConfig.Builder builder = cloudTrailConfig.toBuilder();
        configurer.accept(builder);
        this.cloudTrailConfig = builder.build();
        cloudTrailConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Batch-specific settings such as runner mode and Docker network.
     *
     * @return the Batch configuration
     */
    public BatchConfig getBatchConfig() {
        return batchConfig;
    }

    /**
     * Configures Batch-specific settings such as runner mode and Docker network.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withBatchConfig(c -> c.runnerMode("deferred"));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link BatchConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withBatchConfig(Consumer<BatchConfig.Builder> configurer) {
        BatchConfig.Builder builder = batchConfig.toBuilder();
        configurer.accept(builder);
        this.batchConfig = builder.build();
        batchConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * RDS Data API-specific settings such as transaction TTL.
     *
     * @return the RDS Data configuration
     */
    public RdsDataConfig getRdsDataConfig() {
        return rdsDataConfig;
    }

    /**
     * Configures RDS Data API-specific settings such as transaction TTL.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withRdsDataConfig(c -> c.transactionTtlSeconds(300));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link RdsDataConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withRdsDataConfig(Consumer<RdsDataConfig.Builder> configurer) {
        RdsDataConfig.Builder builder = rdsDataConfig.toBuilder();
        configurer.accept(builder);
        this.rdsDataConfig = builder.build();
        rdsDataConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * DocumentDB-specific settings such as mock mode, default image and Docker network.
     *
     * @return the DocumentDB configuration
     */
    public DocumentDbConfig getDocumentDbConfig() {
        return documentDbConfig;
    }

    /**
     * Configures DocumentDB-specific settings such as mock mode, default image and Docker network.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withDocumentDbConfig(c -> c
     *         .mock(true)
     *         .defaultImage("mongo:8.0"));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link DocumentDbConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withDocumentDbConfig(Consumer<DocumentDbConfig.Builder> configurer) {
        DocumentDbConfig.Builder builder = documentDbConfig.toBuilder();
        configurer.accept(builder);
        this.documentDbConfig = builder.build();
        documentDbConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * EMR-specific settings such as default release label and cluster startup delay.
     *
     * @return the EMR configuration
     */
    public EmrConfig getEmrConfig() {
        return emrConfig;
    }

    /**
     * Configures EMR-specific settings such as default release label and cluster startup delay.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withEmrConfig(c -> c.defaultReleaseLabel("emr-7.8.0"));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link EmrConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withEmrConfig(Consumer<EmrConfig.Builder> configurer) {
        EmrConfig.Builder builder = emrConfig.toBuilder();
        configurer.accept(builder);
        this.emrConfig = builder.build();
        emrConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * WAF V2-specific settings.
     *
     * @return the WAF V2 configuration
     */
    public WafV2Config getWafV2Config() {
        return wafV2Config;
    }

    /**
     * Configures WAF V2-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withWafV2Config(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link WafV2Config.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withWafV2Config(Consumer<WafV2Config.Builder> configurer) {
        WafV2Config.Builder builder = wafV2Config.toBuilder();
        configurer.accept(builder);
        this.wafV2Config = builder.build();
        wafV2Config.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * IoT Core-specific settings such as the embedded MQTT broker.
     *
     * @return the IoT Core configuration
     */
    public IotConfig getIotConfig() {
        return iotConfig;
    }

    /**
     * Configures IoT Core-specific settings such as the embedded MQTT broker.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withIotConfig(c -> c
     *         .mqttAutoStart(true)
     *         .mqttPort(1883));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link IotConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withIotConfig(Consumer<IotConfig.Builder> configurer) {
        IotConfig.Builder builder = iotConfig.toBuilder();
        configurer.accept(builder);
        this.iotConfig = builder.build();
        configureExposedPorts();
        iotConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * IoT Data Plane-specific settings.
     *
     * @return the IoT Data Plane configuration
     */
    public IotDataConfig getIotDataConfig() {
        return iotDataConfig;
    }

    /**
     * Configures IoT Data Plane-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withIotDataConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link IotDataConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withIotDataConfig(Consumer<IotDataConfig.Builder> configurer) {
        IotDataConfig.Builder builder = iotDataConfig.toBuilder();
        configurer.accept(builder);
        this.iotDataConfig = builder.build();
        iotDataConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Lightsail-specific settings.
     *
     * @return the Lightsail configuration
     */
    public LightsailConfig getLightsailConfig() {
        return lightsailConfig;
    }

    /**
     * Configures Lightsail-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withLightsailConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link LightsailConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withLightsailConfig(Consumer<LightsailConfig.Builder> configurer) {
        LightsailConfig.Builder builder = lightsailConfig.toBuilder();
        configurer.accept(builder);
        this.lightsailConfig = builder.build();
        lightsailConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Cloud Control API-specific settings.
     *
     * @return the Cloud Control API configuration
     */
    public CloudControlConfig getCloudControlConfig() {
        return cloudControlConfig;
    }

    /**
     * Configures Cloud Control API-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withCloudControlConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link CloudControlConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withCloudControlConfig(Consumer<CloudControlConfig.Builder> configurer) {
        CloudControlConfig.Builder builder = cloudControlConfig.toBuilder();
        configurer.accept(builder);
        this.cloudControlConfig = builder.build();
        cloudControlConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * S3 Vectors-specific settings.
     *
     * @return the S3 Vectors configuration
     */
    public S3VectorsConfig getS3VectorsConfig() {
        return s3VectorsConfig;
    }

    /**
     * Configures S3 Vectors-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withS3VectorsConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link S3VectorsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withS3VectorsConfig(Consumer<S3VectorsConfig.Builder> configurer) {
        S3VectorsConfig.Builder builder = s3VectorsConfig.toBuilder();
        configurer.accept(builder);
        this.s3VectorsConfig = builder.build();
        s3VectorsConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Elastic Beanstalk-specific settings.
     *
     * @return the Elastic Beanstalk configuration
     */
    public ElasticBeanstalkConfig getElasticBeanstalkConfig() {
        return elasticBeanstalkConfig;
    }

    /**
     * Configures Elastic Beanstalk-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withElasticBeanstalkConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ElasticBeanstalkConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withElasticBeanstalkConfig(Consumer<ElasticBeanstalkConfig.Builder> configurer) {
        ElasticBeanstalkConfig.Builder builder = elasticBeanstalkConfig.toBuilder();
        configurer.accept(builder);
        this.elasticBeanstalkConfig = builder.build();
        elasticBeanstalkConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * CodePipeline-specific settings.
     *
     * @return the CodePipeline configuration
     */
    public CodePipelineConfig getCodePipelineConfig() {
        return codePipelineConfig;
    }

    /**
     * Configures CodePipeline-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withCodePipelineConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link CodePipelineConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withCodePipelineConfig(Consumer<CodePipelineConfig.Builder> configurer) {
        CodePipelineConfig.Builder builder = codePipelineConfig.toBuilder();
        configurer.accept(builder);
        this.codePipelineConfig = builder.build();
        codePipelineConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Amazon MQ-specific settings such as mock mode and default image.
     *
     * @return the Amazon MQ configuration
     */
    public AmazonMqConfig getAmazonMqConfig() {
        return amazonMqConfig;
    }

    /**
     * Configures Amazon MQ-specific settings such as mock mode and default image.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withAmazonMqConfig(c -> c
     *         .mock(true)
     *         .defaultImage("rabbitmq:4-management"));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link AmazonMqConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withAmazonMqConfig(Consumer<AmazonMqConfig.Builder> configurer) {
        AmazonMqConfig.Builder builder = amazonMqConfig.toBuilder();
        configurer.accept(builder);
        this.amazonMqConfig = builder.build();
        amazonMqConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * MemoryDB-specific settings such as mock mode, proxy port range and default image.
     *
     * @return the MemoryDB configuration
     */
    public MemoryDbConfig getMemoryDbConfig() {
        return memoryDbConfig;
    }

    /**
     * Configures MemoryDB-specific settings such as mock mode, proxy port range and default image.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withMemoryDbConfig(c -> c
     *         .mock(true)
     *         .proxyPortRange(6400, 20)
     *         .defaultImage("valkey/valkey:9"));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link MemoryDbConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withMemoryDbConfig(Consumer<MemoryDbConfig.Builder> configurer) {
        MemoryDbConfig.Builder builder = memoryDbConfig.toBuilder();
        configurer.accept(builder);
        this.memoryDbConfig = builder.build();
        configureExposedPorts();
        memoryDbConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * CloudWatch RUM (Real User Monitoring)-specific settings.
     *
     * @return the RUM configuration
     */
    public RumConfig getRumConfig() {
        return rumConfig;
    }

    /**
     * Configures CloudWatch RUM (Real User Monitoring)-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withRumConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link RumConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withRumConfig(Consumer<RumConfig.Builder> configurer) {
        RumConfig.Builder builder = rumConfig.toBuilder();
        configurer.accept(builder);
        this.rumConfig = builder.build();
        rumConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * S3 Tables-specific settings.
     *
     * @return the S3 Tables configuration
     */
    public S3TablesConfig getS3TablesConfig() {
        return s3TablesConfig;
    }

    /**
     * Configures S3 Tables-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withS3TablesConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link S3TablesConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withS3TablesConfig(Consumer<S3TablesConfig.Builder> configurer) {
        S3TablesConfig.Builder builder = s3TablesConfig.toBuilder();
        configurer.accept(builder);
        this.s3TablesConfig = builder.build();
        s3TablesConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Application Auto Scaling-specific settings.
     *
     * @return the Application Auto Scaling configuration
     */
    public ApplicationAutoScalingConfig getApplicationAutoScalingConfig() {
        return applicationAutoScalingConfig;
    }

    /**
     * Configures Application Auto Scaling-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withApplicationAutoScalingConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ApplicationAutoScalingConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withApplicationAutoScalingConfig(Consumer<ApplicationAutoScalingConfig.Builder> configurer) {
        ApplicationAutoScalingConfig.Builder builder = applicationAutoScalingConfig.toBuilder();
        configurer.accept(builder);
        this.applicationAutoScalingConfig = builder.build();
        applicationAutoScalingConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * SWF (Simple Workflow Service)-specific settings such as the timeout sweep.
     *
     * @return the SWF configuration
     */
    public SwfConfig getSwfConfig() {
        return swfConfig;
    }

    /**
     * Configures SWF (Simple Workflow Service)-specific settings such as the timeout sweep.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withSwfConfig(c -> c
     *         .timeoutSweepEnabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link SwfConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withSwfConfig(Consumer<SwfConfig.Builder> configurer) {
        SwfConfig.Builder builder = swfConfig.toBuilder();
        configurer.accept(builder);
        this.swfConfig = builder.build();
        swfConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Kinesis Analytics (Managed Service for Apache Flink)-specific settings such as mock mode
     * and default image.
     *
     * @return the Kinesis Analytics configuration
     */
    public KinesisAnalyticsConfig getKinesisAnalyticsConfig() {
        return kinesisAnalyticsConfig;
    }

    /**
     * Configures Kinesis Analytics (Managed Service for Apache Flink)-specific settings such as
     * mock mode and default image.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withKinesisAnalyticsConfig(c -> c
     *         .mock(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link KinesisAnalyticsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withKinesisAnalyticsConfig(Consumer<KinesisAnalyticsConfig.Builder> configurer) {
        KinesisAnalyticsConfig.Builder builder = kinesisAnalyticsConfig.toBuilder();
        configurer.accept(builder);
        this.kinesisAnalyticsConfig = builder.build();
        kinesisAnalyticsConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * MWAA (Managed Workflows for Apache Airflow)-specific settings such as mock mode, proxy
     * port range and supported Airflow versions.
     *
     * @return the MWAA configuration
     */
    public MwaaConfig getMwaaConfig() {
        return mwaaConfig;
    }

    /**
     * Configures MWAA (Managed Workflows for Apache Airflow)-specific settings such as mock
     * mode, proxy port range and supported Airflow versions.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withMwaaConfig(c -> c
     *         .mock(true)
     *         .proxyPortRange(8700, 50)
     *         .defaultVersion("2.10.5"));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link MwaaConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withMwaaConfig(Consumer<MwaaConfig.Builder> configurer) {
        MwaaConfig.Builder builder = mwaaConfig.toBuilder();
        configurer.accept(builder);
        this.mwaaConfig = builder.build();
        configureExposedPorts();
        mwaaConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * GuardDuty-specific settings.
     *
     * @return the GuardDuty configuration
     */
    public GuardDutyConfig getGuardDutyConfig() {
        return guardDutyConfig;
    }

    /**
     * Configures GuardDuty-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withGuardDutyConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link GuardDutyConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withGuardDutyConfig(Consumer<GuardDutyConfig.Builder> configurer) {
        GuardDutyConfig.Builder builder = guardDutyConfig.toBuilder();
        configurer.accept(builder);
        this.guardDutyConfig = builder.build();
        guardDutyConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * CloudHSM v2-specific settings.
     *
     * @return the CloudHSM v2 configuration
     */
    public CloudHsmV2Config getCloudHsmV2Config() {
        return cloudHsmV2Config;
    }

    /**
     * Configures CloudHSM v2-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withCloudHsmV2Config(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link CloudHsmV2Config.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withCloudHsmV2Config(Consumer<CloudHsmV2Config.Builder> configurer) {
        CloudHsmV2Config.Builder builder = cloudHsmV2Config.toBuilder();
        configurer.accept(builder);
        this.cloudHsmV2Config = builder.build();
        cloudHsmV2Config.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * EMR Serverless-specific settings.
     *
     * @return the EMR Serverless configuration
     */
    public EmrServerlessConfig getEmrServerlessConfig() {
        return emrServerlessConfig;
    }

    /**
     * Configures EMR Serverless-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withEmrServerlessConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives an {@link EmrServerlessConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withEmrServerlessConfig(Consumer<EmrServerlessConfig.Builder> configurer) {
        EmrServerlessConfig.Builder builder = emrServerlessConfig.toBuilder();
        configurer.accept(builder);
        this.emrServerlessConfig = builder.build();
        emrServerlessConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * FIS (Fault Injection Simulator)-specific settings.
     *
     * @return the FIS configuration
     */
    public FisConfig getFisConfig() {
        return fisConfig;
    }

    /**
     * Configures FIS (Fault Injection Simulator)-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withFisConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link FisConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withFisConfig(Consumer<FisConfig.Builder> configurer) {
        FisConfig.Builder builder = fisConfig.toBuilder();
        configurer.accept(builder);
        this.fisConfig = builder.build();
        fisConfig.applyEnvVarsToContainer(this);
        return this;
    }


    /**
     * Connect-specific settings.
     *
     * @return the Connect configuration
     */
    public ConnectConfig getConnectConfig() {
        return connectConfig;
    }

    /**
     * Configures Connect-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withConnectConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ConnectConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withConnectConfig(Consumer<ConnectConfig.Builder> configurer) {
        ConnectConfig.Builder builder = connectConfig.toBuilder();
        configurer.accept(builder);
        this.connectConfig = builder.build();
        connectConfig.applyEnvVarsToContainer(this);
        return this;
    }


    /**
     * SSO Admin-specific settings.
     *
     * @return the SSO Admin configuration
     */
    public SsoAdminConfig getSsoAdminConfig() {
        return ssoAdminConfig;
    }

    /**
     * Configures SSO Admin-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withSsoAdminConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link SsoAdminConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withSsoAdminConfig(Consumer<SsoAdminConfig.Builder> configurer) {
        SsoAdminConfig.Builder builder = ssoAdminConfig.toBuilder();
        configurer.accept(builder);
        this.ssoAdminConfig = builder.build();
        ssoAdminConfig.applyEnvVarsToContainer(this);
        return this;
    }


    /**
     * APS (Prometheus)-specific settings.
     *
     * @return the APS (Prometheus) configuration
     */
    public ApsConfig getApsConfig() {
        return apsConfig;
    }

    /**
     * Configures APS (Prometheus)-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withApsConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives an {@link ApsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withApsConfig(Consumer<ApsConfig.Builder> configurer) {
        ApsConfig.Builder builder = apsConfig.toBuilder();
        configurer.accept(builder);
        this.apsConfig = builder.build();
        apsConfig.applyEnvVarsToContainer(this);
        return this;
    }


    /**
     * CodeGuru Reviewer-specific settings.
     *
     * @return the CodeGuru Reviewer configuration
     */
    public CodeGuruReviewerConfig getCodeGuruReviewerConfig() {
        return codeGuruReviewerConfig;
    }

    /**
     * Configures CodeGuru Reviewer-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withCodeGuruReviewerConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link CodeGuruReviewerConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withCodeGuruReviewerConfig(Consumer<CodeGuruReviewerConfig.Builder> configurer) {
        CodeGuruReviewerConfig.Builder builder = codeGuruReviewerConfig.toBuilder();
        configurer.accept(builder);
        this.codeGuruReviewerConfig = builder.build();
        codeGuruReviewerConfig.applyEnvVarsToContainer(this);
        return this;
    }


    /**
     * Control Tower-specific settings.
     *
     * @return the Control Tower configuration
     */
    public ControlTowerConfig getControlTowerConfig() {
        return controlTowerConfig;
    }

    /**
     * Configures Control Tower-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withControlTowerConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ControlTowerConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withControlTowerConfig(Consumer<ControlTowerConfig.Builder> configurer) {
        ControlTowerConfig.Builder builder = controlTowerConfig.toBuilder();
        configurer.accept(builder);
        this.controlTowerConfig = builder.build();
        controlTowerConfig.applyEnvVarsToContainer(this);
        return this;
    }


    /**
     * Route 53 Resolver-specific settings.
     *
     * @return the Route 53 Resolver configuration
     */
    public Route53ResolverConfig getRoute53ResolverConfig() {
        return route53ResolverConfig;
    }

    /**
     * Configures Route 53 Resolver-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withRoute53ResolverConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link Route53ResolverConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withRoute53ResolverConfig(Consumer<Route53ResolverConfig.Builder> configurer) {
        Route53ResolverConfig.Builder builder = route53ResolverConfig.toBuilder();
        configurer.accept(builder);
        this.route53ResolverConfig = builder.build();
        route53ResolverConfig.applyEnvVarsToContainer(this);
        return this;
    }


    /**
     * Network Firewall-specific settings.
     *
     * @return the Network Firewall configuration
     */
    public NetworkFirewallConfig getNetworkFirewallConfig() {
        return networkFirewallConfig;
    }

    /**
     * Configures Network Firewall-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withNetworkFirewallConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link NetworkFirewallConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withNetworkFirewallConfig(Consumer<NetworkFirewallConfig.Builder> configurer) {
        NetworkFirewallConfig.Builder builder = networkFirewallConfig.toBuilder();
        configurer.accept(builder);
        this.networkFirewallConfig = builder.build();
        networkFirewallConfig.applyEnvVarsToContainer(this);
        return this;
    }


    /**
     * Service Catalog-specific settings.
     *
     * @return the Service Catalog configuration
     */
    public ServiceCatalogConfig getServiceCatalogConfig() {
        return serviceCatalogConfig;
    }

    /**
     * Configures Service Catalog-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withServiceCatalogConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ServiceCatalogConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withServiceCatalogConfig(Consumer<ServiceCatalogConfig.Builder> configurer) {
        ServiceCatalogConfig.Builder builder = serviceCatalogConfig.toBuilder();
        configurer.accept(builder);
        this.serviceCatalogConfig = builder.build();
        serviceCatalogConfig.applyEnvVarsToContainer(this);
        return this;
    }


    /**
     * Service Quotas-specific settings.
     *
     * @return the Service Quotas configuration
     */
    public ServiceQuotasConfig getServiceQuotasConfig() {
        return serviceQuotasConfig;
    }

    /**
     * Configures Service Quotas-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withServiceQuotasConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ServiceQuotasConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withServiceQuotasConfig(Consumer<ServiceQuotasConfig.Builder> configurer) {
        ServiceQuotasConfig.Builder builder = serviceQuotasConfig.toBuilder();
        configurer.accept(builder);
        this.serviceQuotasConfig = builder.build();
        serviceQuotasConfig.applyEnvVarsToContainer(this);
        return this;
    }


    /**
     * RAM-specific settings.
     *
     * @return the RAM configuration
     */
    public RamConfig getRamConfig() {
        return ramConfig;
    }

    /**
     * Configures RAM-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withRamConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link RamConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withRamConfig(Consumer<RamConfig.Builder> configurer) {
        RamConfig.Builder builder = ramConfig.toBuilder();
        configurer.accept(builder);
        this.ramConfig = builder.build();
        ramConfig.applyEnvVarsToContainer(this);
        return this;
    }


    /**
     * Lake Formation-specific settings.
     *
     * @return the Lake Formation configuration
     */
    public LakeFormationConfig getLakeFormationConfig() {
        return lakeFormationConfig;
    }

    /**
     * Configures Lake Formation-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withLakeFormationConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link LakeFormationConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withLakeFormationConfig(Consumer<LakeFormationConfig.Builder> configurer) {
        LakeFormationConfig.Builder builder = lakeFormationConfig.toBuilder();
        configurer.accept(builder);
        this.lakeFormationConfig = builder.build();
        lakeFormationConfig.applyEnvVarsToContainer(this);
        return this;
    }


    /**
     * EFS-specific settings.
     *
     * @return the EFS configuration
     */
    public EfsConfig getEfsConfig() {
        return efsConfig;
    }

    /**
     * Configures EFS-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withEfsConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives an {@link EfsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withEfsConfig(Consumer<EfsConfig.Builder> configurer) {
        EfsConfig.Builder builder = efsConfig.toBuilder();
        configurer.accept(builder);
        this.efsConfig = builder.build();
        efsConfig.applyEnvVarsToContainer(this);
        return this;
    }


    /**
     * Resource Explorer v2-specific settings.
     *
     * @return the Resource Explorer v2 configuration
     */
    public ResourceExplorer2Config getResourceExplorer2Config() {
        return resourceExplorer2Config;
    }

    /**
     * Configures Resource Explorer v2-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withResourceExplorer2Config(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ResourceExplorer2Config.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withResourceExplorer2Config(Consumer<ResourceExplorer2Config.Builder> configurer) {
        ResourceExplorer2Config.Builder builder = resourceExplorer2Config.toBuilder();
        configurer.accept(builder);
        this.resourceExplorer2Config = builder.build();
        resourceExplorer2Config.applyEnvVarsToContainer(this);
        return this;
    }


    /**
     * Redshift-specific settings.
     *
     * @return the Redshift configuration
     */
    public RedshiftConfig getRedshiftConfig() {
        return redshiftConfig;
    }

    /**
     * Configures Redshift-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withRedshiftConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link RedshiftConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withRedshiftConfig(Consumer<RedshiftConfig.Builder> configurer) {
        RedshiftConfig.Builder builder = redshiftConfig.toBuilder();
        configurer.accept(builder);
        this.redshiftConfig = builder.build();
        redshiftConfig.applyEnvVarsToContainer(this);
        return this;
    }


    /**
     * Organizations-specific settings.
     *
     * @return the Organizations configuration
     */
    public OrganizationsConfig getOrganizationsConfig() {
        return organizationsConfig;
    }

    /**
     * Configures Organizations-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withOrganizationsConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives an {@link OrganizationsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withOrganizationsConfig(Consumer<OrganizationsConfig.Builder> configurer) {
        OrganizationsConfig.Builder builder = organizationsConfig.toBuilder();
        configurer.accept(builder);
        this.organizationsConfig = builder.build();
        organizationsConfig.applyEnvVarsToContainer(this);
        return this;
    }


    /**
     * Comprehend-specific settings.
     *
     * @return the Comprehend configuration
     */
    public ComprehendConfig getComprehendConfig() {
        return comprehendConfig;
    }

    /**
     * Configures Comprehend-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withComprehendConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ComprehendConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withComprehendConfig(Consumer<ComprehendConfig.Builder> configurer) {
        ComprehendConfig.Builder builder = comprehendConfig.toBuilder();
        configurer.accept(builder);
        this.comprehendConfig = builder.build();
        comprehendConfig.applyEnvVarsToContainer(this);
        return this;
    }


    /**
     * Rekognition-specific settings.
     *
     * @return the Rekognition configuration
     */
    public RekognitionConfig getRekognitionConfig() {
        return rekognitionConfig;
    }

    /**
     * Configures Rekognition-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withRekognitionConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link RekognitionConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withRekognitionConfig(Consumer<RekognitionConfig.Builder> configurer) {
        RekognitionConfig.Builder builder = rekognitionConfig.toBuilder();
        configurer.accept(builder);
        this.rekognitionConfig = builder.build();
        rekognitionConfig.applyEnvVarsToContainer(this);
        return this;
    }


    /**
     * Transcribe-specific settings.
     *
     * @return the Transcribe configuration
     */
    public TranscribeConfig getTranscribeConfig() {
        return transcribeConfig;
    }

    /**
     * Configures Transcribe-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withTranscribeConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link TranscribeConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withTranscribeConfig(Consumer<TranscribeConfig.Builder> configurer) {
        TranscribeConfig.Builder builder = transcribeConfig.toBuilder();
        configurer.accept(builder);
        this.transcribeConfig = builder.build();
        transcribeConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Redshift Data API-specific settings.
     *
     * @return the Redshift Data API configuration
     */
    public RedshiftDataConfig getRedshiftDataConfig() {
        return redshiftDataConfig;
    }

    /**
     * Configures Redshift Data API-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withRedshiftDataConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link RedshiftDataConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withRedshiftDataConfig(Consumer<RedshiftDataConfig.Builder> configurer) {
        RedshiftDataConfig.Builder builder = redshiftDataConfig.toBuilder();
        configurer.accept(builder);
        this.redshiftDataConfig = builder.build();
        redshiftDataConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Redshift Serverless-specific settings.
     *
     * @return the Redshift Serverless configuration
     */
    public RedshiftServerlessConfig getRedshiftServerlessConfig() {
        return redshiftServerlessConfig;
    }

    /**
     * Configures Redshift Serverless-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withRedshiftServerlessConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link RedshiftServerlessConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withRedshiftServerlessConfig(Consumer<RedshiftServerlessConfig.Builder> configurer) {
        RedshiftServerlessConfig.Builder builder = redshiftServerlessConfig.toBuilder();
        configurer.accept(builder);
        this.redshiftServerlessConfig = builder.build();
        redshiftServerlessConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Bedrock-specific settings.
     *
     * @return the Bedrock configuration
     */
    public BedrockConfig getBedrockConfig() {
        return bedrockConfig;
    }

    /**
     * Configures Bedrock-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withBedrockConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link BedrockConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withBedrockConfig(Consumer<BedrockConfig.Builder> configurer) {
        BedrockConfig.Builder builder = bedrockConfig.toBuilder();
        configurer.accept(builder);
        this.bedrockConfig = builder.build();
        bedrockConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Translate-specific settings.
     *
     * @return the Translate configuration
     */
    public TranslateConfig getTranslateConfig() {
        return translateConfig;
    }

    /**
     * Configures Translate-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withTranslateConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link TranslateConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withTranslateConfig(Consumer<TranslateConfig.Builder> configurer) {
        TranslateConfig.Builder builder = translateConfig.toBuilder();
        configurer.accept(builder);
        this.translateConfig = builder.build();
        translateConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * OAM (CloudWatch Observability Access Manager)-specific settings.
     *
     * @return the OAM (CloudWatch Observability Access Manager) configuration
     */
    public OamConfig getOamConfig() {
        return oamConfig;
    }

    /**
     * Configures OAM (CloudWatch Observability Access Manager)-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withOamConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link OamConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withOamConfig(Consumer<OamConfig.Builder> configurer) {
        OamConfig.Builder builder = oamConfig.toBuilder();
        configurer.accept(builder);
        this.oamConfig = builder.build();
        oamConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * BCM Pricing Calculator-specific settings.
     *
     * @return the BCM Pricing Calculator configuration
     */
    public BcmPricingCalculatorConfig getBcmPricingCalculatorConfig() {
        return bcmPricingCalculatorConfig;
    }

    /**
     * Configures BCM Pricing Calculator-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withBcmPricingCalculatorConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link BcmPricingCalculatorConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withBcmPricingCalculatorConfig(Consumer<BcmPricingCalculatorConfig.Builder> configurer) {
        BcmPricingCalculatorConfig.Builder builder = bcmPricingCalculatorConfig.toBuilder();
        configurer.accept(builder);
        this.bcmPricingCalculatorConfig = builder.build();
        bcmPricingCalculatorConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Timestream for InfluxDB-specific settings.
     *
     * @return the Timestream for InfluxDB configuration
     */
    public TimestreamInfluxDbConfig getTimestreamInfluxDbConfig() {
        return timestreamInfluxDbConfig;
    }

    /**
     * Configures Timestream for InfluxDB-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withTimestreamInfluxDbConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link TimestreamInfluxDbConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withTimestreamInfluxDbConfig(Consumer<TimestreamInfluxDbConfig.Builder> configurer) {
        TimestreamInfluxDbConfig.Builder builder = timestreamInfluxDbConfig.toBuilder();
        configurer.accept(builder);
        this.timestreamInfluxDbConfig = builder.build();
        timestreamInfluxDbConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * SageMaker-specific settings.
     *
     * @return the SageMaker configuration
     */
    public SageMakerConfig getSageMakerConfig() {
        return sageMakerConfig;
    }

    /**
     * Configures SageMaker-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withSageMakerConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link SageMakerConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withSageMakerConfig(Consumer<SageMakerConfig.Builder> configurer) {
        SageMakerConfig.Builder builder = sageMakerConfig.toBuilder();
        configurer.accept(builder);
        this.sageMakerConfig = builder.build();
        sageMakerConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * SSO OIDC (IAM Identity Center OIDC)-specific settings.
     *
     * @return the SSO OIDC (IAM Identity Center OIDC) configuration
     */
    public SsoOidcConfig getSsoOidcConfig() {
        return ssoOidcConfig;
    }

    /**
     * Configures SSO OIDC (IAM Identity Center OIDC)-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withSsoOidcConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link SsoOidcConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withSsoOidcConfig(Consumer<SsoOidcConfig.Builder> configurer) {
        SsoOidcConfig.Builder builder = ssoOidcConfig.toBuilder();
        configurer.accept(builder);
        this.ssoOidcConfig = builder.build();
        ssoOidcConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Macie-specific settings.
     *
     * @return the Macie configuration
     */
    public Macie2Config getMacie2Config() {
        return macie2Config;
    }

    /**
     * Configures Macie-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withMacie2Config(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link Macie2Config.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withMacie2Config(Consumer<Macie2Config.Builder> configurer) {
        Macie2Config.Builder builder = macie2Config.toBuilder();
        configurer.accept(builder);
        this.macie2Config = builder.build();
        macie2Config.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Account Management-specific settings.
     *
     * @return the Account Management configuration
     */
    public AccountConfig getAccountConfig() {
        return accountConfig;
    }

    /**
     * Configures Account Management-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withAccountConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link AccountConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withAccountConfig(Consumer<AccountConfig.Builder> configurer) {
        AccountConfig.Builder builder = accountConfig.toBuilder();
        configurer.accept(builder);
        this.accountConfig = builder.build();
        accountConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * IAM Access Analyzer-specific settings.
     *
     * @return the IAM Access Analyzer configuration
     */
    public AccessAnalyzerConfig getAccessAnalyzerConfig() {
        return accessAnalyzerConfig;
    }

    /**
     * Configures IAM Access Analyzer-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withAccessAnalyzerConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link AccessAnalyzerConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withAccessAnalyzerConfig(Consumer<AccessAnalyzerConfig.Builder> configurer) {
        AccessAnalyzerConfig.Builder builder = accessAnalyzerConfig.toBuilder();
        configurer.accept(builder);
        this.accessAnalyzerConfig = builder.build();
        accessAnalyzerConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Identity Store-specific settings.
     *
     * @return the Identity Store configuration
     */
    public IdentityStoreConfig getIdentityStoreConfig() {
        return identityStoreConfig;
    }

    /**
     * Configures Identity Store-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withIdentityStoreConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link IdentityStoreConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withIdentityStoreConfig(Consumer<IdentityStoreConfig.Builder> configurer) {
        IdentityStoreConfig.Builder builder = identityStoreConfig.toBuilder();
        configurer.accept(builder);
        this.identityStoreConfig = builder.build();
        identityStoreConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Budgets-specific settings.
     *
     * @return the Budgets configuration
     */
    public BudgetsConfig getBudgetsConfig() {
        return budgetsConfig;
    }

    /**
     * Configures Budgets-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withBudgetsConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link BudgetsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withBudgetsConfig(Consumer<BudgetsConfig.Builder> configurer) {
        BudgetsConfig.Builder builder = budgetsConfig.toBuilder();
        configurer.accept(builder);
        this.budgetsConfig = builder.build();
        budgetsConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Inspector-specific settings.
     *
     * @return the Inspector configuration
     */
    public Inspector2Config getInspector2Config() {
        return inspector2Config;
    }

    /**
     * Configures Inspector-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withInspector2Config(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link Inspector2Config.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withInspector2Config(Consumer<Inspector2Config.Builder> configurer) {
        Inspector2Config.Builder builder = inspector2Config.toBuilder();
        configurer.accept(builder);
        this.inspector2Config = builder.build();
        inspector2Config.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Security Hub-specific settings.
     *
     * @return the Security Hub configuration
     */
    public SecurityHubConfig getSecurityHubConfig() {
        return securityHubConfig;
    }

    /**
     * Configures Security Hub-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withSecurityHubConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link SecurityHubConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withSecurityHubConfig(Consumer<SecurityHubConfig.Builder> configurer) {
        SecurityHubConfig.Builder builder = securityHubConfig.toBuilder();
        configurer.accept(builder);
        this.securityHubConfig = builder.build();
        securityHubConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Detective-specific settings.
     *
     * @return the Detective configuration
     */
    public DetectiveConfig getDetectiveConfig() {
        return detectiveConfig;
    }

    /**
     * Configures Detective-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withDetectiveConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link DetectiveConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withDetectiveConfig(Consumer<DetectiveConfig.Builder> configurer) {
        DetectiveConfig.Builder builder = detectiveConfig.toBuilder();
        configurer.accept(builder);
        this.detectiveConfig = builder.build();
        detectiveConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Verified Permissions-specific settings.
     *
     * @return the Verified Permissions configuration
     */
    public VerifiedPermissionsConfig getVerifiedPermissionsConfig() {
        return verifiedPermissionsConfig;
    }

    /**
     * Configures Verified Permissions-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withVerifiedPermissionsConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link VerifiedPermissionsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withVerifiedPermissionsConfig(Consumer<VerifiedPermissionsConfig.Builder> configurer) {
        VerifiedPermissionsConfig.Builder builder = verifiedPermissionsConfig.toBuilder();
        configurer.accept(builder);
        this.verifiedPermissionsConfig = builder.build();
        verifiedPermissionsConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Control Catalog-specific settings.
     *
     * @return the Control Catalog configuration
     */
    public ControlCatalogConfig getControlCatalogConfig() {
        return controlCatalogConfig;
    }

    /**
     * Configures Control Catalog-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withControlCatalogConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ControlCatalogConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withControlCatalogConfig(Consumer<ControlCatalogConfig.Builder> configurer) {
        ControlCatalogConfig.Builder builder = controlCatalogConfig.toBuilder();
        configurer.accept(builder);
        this.controlCatalogConfig = builder.build();
        controlCatalogConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * AppIntegrations-specific settings.
     *
     * @return the AppIntegrations configuration
     */
    public AppIntegrationsConfig getAppIntegrationsConfig() {
        return appIntegrationsConfig;
    }

    /**
     * Configures AppIntegrations-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withAppIntegrationsConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link AppIntegrationsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withAppIntegrationsConfig(Consumer<AppIntegrationsConfig.Builder> configurer) {
        AppIntegrationsConfig.Builder builder = appIntegrationsConfig.toBuilder();
        configurer.accept(builder);
        this.appIntegrationsConfig = builder.build();
        appIntegrationsConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * DLM (Data Lifecycle Manager)-specific settings.
     *
     * @return the DLM (Data Lifecycle Manager) configuration
     */
    public DlmConfig getDlmConfig() {
        return dlmConfig;
    }

    /**
     * Configures DLM (Data Lifecycle Manager)-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withDlmConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link DlmConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withDlmConfig(Consumer<DlmConfig.Builder> configurer) {
        DlmConfig.Builder builder = dlmConfig.toBuilder();
        configurer.accept(builder);
        this.dlmConfig = builder.build();
        dlmConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Cognito Identity-specific settings.
     *
     * @return the Cognito Identity configuration
     */
    public CognitoIdentityConfig getCognitoIdentityConfig() {
        return cognitoIdentityConfig;
    }

    /**
     * Configures Cognito Identity-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withCognitoIdentityConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link CognitoIdentityConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withCognitoIdentityConfig(Consumer<CognitoIdentityConfig.Builder> configurer) {
        CognitoIdentityConfig.Builder builder = cognitoIdentityConfig.toBuilder();
        configurer.accept(builder);
        this.cognitoIdentityConfig = builder.build();
        cognitoIdentityConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Global Accelerator-specific settings.
     *
     * @return the Global Accelerator configuration
     */
    public GlobalAcceleratorConfig getGlobalAcceleratorConfig() {
        return globalAcceleratorConfig;
    }

    /**
     * Configures Global Accelerator-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withGlobalAcceleratorConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link GlobalAcceleratorConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withGlobalAcceleratorConfig(Consumer<GlobalAcceleratorConfig.Builder> configurer) {
        GlobalAcceleratorConfig.Builder builder = globalAcceleratorConfig.toBuilder();
        configurer.accept(builder);
        this.globalAcceleratorConfig = builder.build();
        globalAcceleratorConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * DataSync-specific settings.
     *
     * @return the DataSync configuration
     */
    public DataSyncConfig getDataSyncConfig() {
        return dataSyncConfig;
    }

    /**
     * Configures DataSync-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withDataSyncConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link DataSyncConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withDataSyncConfig(Consumer<DataSyncConfig.Builder> configurer) {
        DataSyncConfig.Builder builder = dataSyncConfig.toBuilder();
        configurer.accept(builder);
        this.dataSyncConfig = builder.build();
        dataSyncConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * CodeArtifact-specific settings.
     *
     * @return the CodeArtifact configuration
     */
    public CodeArtifactConfig getCodeArtifactConfig() {
        return codeArtifactConfig;
    }

    /**
     * Configures CodeArtifact-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withCodeArtifactConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link CodeArtifactConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withCodeArtifactConfig(Consumer<CodeArtifactConfig.Builder> configurer) {
        CodeArtifactConfig.Builder builder = codeArtifactConfig.toBuilder();
        configurer.accept(builder);
        this.codeArtifactConfig = builder.build();
        codeArtifactConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * AWS Marketplace-specific settings.
     *
     * @return the AWS Marketplace configuration
     */
    public MarketplaceConfig getMarketplaceConfig() {
        return marketplaceConfig;
    }

    /**
     * Configures AWS Marketplace-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withMarketplaceConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link MarketplaceConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withMarketplaceConfig(Consumer<MarketplaceConfig.Builder> configurer) {
        MarketplaceConfig.Builder builder = marketplaceConfig.toBuilder();
        configurer.accept(builder);
        this.marketplaceConfig = builder.build();
        marketplaceConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * DMS (Database Migration Service)-specific settings.
     *
     * @return the DMS (Database Migration Service) configuration
     */
    public DmsConfig getDmsConfig() {
        return dmsConfig;
    }

    /**
     * Configures DMS (Database Migration Service)-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withDmsConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link DmsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withDmsConfig(Consumer<DmsConfig.Builder> configurer) {
        DmsConfig.Builder builder = dmsConfig.toBuilder();
        configurer.accept(builder);
        this.dmsConfig = builder.build();
        dmsConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Classic ELB (Elastic Load Balancing, API version 2012-06-01)-specific settings.
     *
     * @return the Classic ELB configuration
     */
    public ElbConfig getElbConfig() {
        return elbConfig;
    }

    /**
     * Configures Classic ELB (Elastic Load Balancing, API version 2012-06-01)-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withElbConfig(c -> c.mock(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ElbConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withElbConfig(Consumer<ElbConfig.Builder> configurer) {
        ElbConfig.Builder builder = elbConfig.toBuilder();
        configurer.accept(builder);
        this.elbConfig = builder.build();
        elbConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Aurora DSQL-specific settings.
     *
     * @return the Aurora DSQL configuration
     */
    public DsqlConfig getDsqlConfig() {
        return dsqlConfig;
    }

    /**
     * Configures Aurora DSQL-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withDsqlConfig(c -> c.mock(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link DsqlConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withDsqlConfig(Consumer<DsqlConfig.Builder> configurer) {
        DsqlConfig.Builder builder = dsqlConfig.toBuilder();
        configurer.accept(builder);
        this.dsqlConfig = builder.build();
        configureExposedPorts();
        dsqlConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * EventBridge V2-specific settings.
     *
     * @return the EventBridge V2 configuration
     */
    public EventBridgeV2Config getEventBridgeV2Config() {
        return eventBridgeV2Config;
    }

    /**
     * Configures EventBridge V2-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withEventBridgeV2Config(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link EventBridgeV2Config.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withEventBridgeV2Config(Consumer<EventBridgeV2Config.Builder> configurer) {
        EventBridgeV2Config.Builder builder = eventBridgeV2Config.toBuilder();
        configurer.accept(builder);
        this.eventBridgeV2Config = builder.build();
        eventBridgeV2Config.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Payment Cryptography-specific settings.
     *
     * @return the Payment Cryptography configuration
     */
    public PaymentCryptographyConfig getPaymentCryptographyConfig() {
        return paymentCryptographyConfig;
    }

    /**
     * Configures Payment Cryptography-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withPaymentCryptographyConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link PaymentCryptographyConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withPaymentCryptographyConfig(Consumer<PaymentCryptographyConfig.Builder> configurer) {
        PaymentCryptographyConfig.Builder builder = paymentCryptographyConfig.toBuilder();
        configurer.accept(builder);
        this.paymentCryptographyConfig = builder.build();
        paymentCryptographyConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Resource Groups-specific settings.
     *
     * @return the Resource Groups configuration
     */
    public ResourceGroupsConfig getResourceGroupsConfig() {
        return resourceGroupsConfig;
    }

    /**
     * Configures Resource Groups-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withResourceGroupsConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link ResourceGroupsConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withResourceGroupsConfig(Consumer<ResourceGroupsConfig.Builder> configurer) {
        ResourceGroupsConfig.Builder builder = resourceGroupsConfig.toBuilder();
        configurer.accept(builder);
        this.resourceGroupsConfig = builder.build();
        resourceGroupsConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * Signer-specific settings.
     *
     * @return the Signer configuration
     */
    public SignerConfig getSignerConfig() {
        return signerConfig;
    }

    /**
     * Configures Signer-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withSignerConfig(c -> c.mockSigningJobs(true));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link SignerConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withSignerConfig(Consumer<SignerConfig.Builder> configurer) {
        SignerConfig.Builder builder = signerConfig.toBuilder();
        configurer.accept(builder);
        this.signerConfig = builder.build();
        signerConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * X-Ray-specific settings.
     *
     * @return the X-Ray configuration
     */
    public XrayConfig getXrayConfig() {
        return xrayConfig;
    }

    /**
     * Configures X-Ray-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withXrayConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link XrayConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withXrayConfig(Consumer<XrayConfig.Builder> configurer) {
        XrayConfig.Builder builder = xrayConfig.toBuilder();
        configurer.accept(builder);
        this.xrayConfig = builder.build();
        xrayConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * EC2 Instance Connect-specific settings.
     *
     * @return the EC2 Instance Connect configuration
     */
    public Ec2InstanceConnectConfig getEc2InstanceConnectConfig() {
        return ec2InstanceConnectConfig;
    }

    /**
     * Configures EC2 Instance Connect-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withEc2InstanceConnectConfig(c -> c.enabled(false));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link Ec2InstanceConnectConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withEc2InstanceConnectConfig(Consumer<Ec2InstanceConnectConfig.Builder> configurer) {
        Ec2InstanceConnectConfig.Builder builder = ec2InstanceConnectConfig.toBuilder();
        configurer.accept(builder);
        this.ec2InstanceConnectConfig = builder.build();
        ec2InstanceConnectConfig.applyEnvVarsToContainer(this);
        return this;
    }

    /**
     * QuickSight-specific settings.
     *
     * @return the QuickSight configuration
     */
    public QuickSightConfig getQuickSightConfig() {
        return quickSightConfig;
    }

    /**
     * Configures QuickSight-specific settings.
     *
     * <pre>{@code
     * new FlociContainer()
     *     .withQuickSightConfig(c -> c.embedBaseUrl("https://quicksight.example.test"));
     * }</pre>
     *
     * @param configurer a consumer that receives a {@link QuickSightConfig.Builder} to modify
     * @return this container instance
     */
    public FlociContainer withQuickSightConfig(Consumer<QuickSightConfig.Builder> configurer) {
        QuickSightConfig.Builder builder = quickSightConfig.toBuilder();
        configurer.accept(builder);
        this.quickSightConfig = builder.build();
        quickSightConfig.applyEnvVarsToContainer(this);
        return this;
    }

    private void preparePersistentStorageForCleanup() {
        if (storageConfig.getHostPersistentPath().isEmpty() || !isRunning()) {
            return;
        }

        // Child containers can create root-owned files in Floci's bind-mounted data directory.
        try {
            ExecResult result = execInContainer("chmod", "-R", "a+rwX", "/app/data");
            if (result.getExitCode() != 0) {
                logger.warn("Failed to make Floci persistent storage deletable: {}", result.getStderr());
            }
        } catch (IOException e) {
            logger.warn("Failed to make Floci persistent storage deletable", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Interrupted while making Floci persistent storage deletable", e);
        }
    }

    private void deletePersistentStorage() {
        storageConfig.getHostPersistentPath().ifPresent(path -> {
            try {
                Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
                    @Override
                    public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
                        deletePath(file);
                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    public FileVisitResult visitFileFailed(Path file, IOException failure) {
                        logger.warn("Failed to visit Floci persistent storage path {}", file, failure);
                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    public FileVisitResult postVisitDirectory(Path directory, IOException failure) {
                        if (failure != null) {
                            logger.warn("Failed to visit Floci persistent storage directory {}", directory, failure);
                        }
                        deletePath(directory);
                        return FileVisitResult.CONTINUE;
                    }
                });
            } catch (IOException e) {
                logger.warn("Failed to delete Floci persistent storage at {}", path, e);
            }
        });
    }

    private static void deletePath(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            logger.warn("Failed to delete Floci persistent storage path {}", path, e);
        }
    }

    /**
     * Configures all exposed ports of the Floci container
     */
    private void configureExposedPorts() {
        withExposedPorts(PORT);

        serviceConfigAccessors.forEach(accessor -> accessor.get().applyExposedPortsToContainer(this));
    }

    /**
     * Mounts into the container any files the service configurations need (e.g. a generated
     * Step Functions mock configuration file). Called from the same places as
     * {@link #configureEnvVars()}; service configs tolerate being invoked more than once, so
     * repeated invocations are harmless.
     */
    private void configureFileMounts() {
        serviceConfigAccessors.forEach(accessor -> accessor.get().applyFileMountsToContainer(this));
    }

    /**
     * Configures environment variables of the Floci container
     */
    private void configureEnvVars() {
        tlsConfig.applyEnvVarsToContainer(this);
        storageConfig.applyEnvVarsToContainer(this);
        duckDbConfig.applyEnvVarsToContainer(this);
        securityConfig.applyEnvVarsToContainer(this);
        protocolsConfig.applyEnvVarsToContainer(this);
        authConfig.applyEnvVarsToContainer(this);
        initHooksConfig.applyEnvVarsToContainer(this);
        partitionsConfig.applyEnvVarsToContainer(this);
        networkConfig.applyEnvVarsToContainer(this);

        // Services config
        serviceConfigAccessors.forEach(accessor -> accessor.get().applyEnvVarsToContainer(this));
    }

    /**
     * Determines whether the Docker socket should be mounted: an explicit {@link #withDockerSocket(boolean)}
     * override always wins; otherwise falls back to {@link #isDockerSocketRequiredByServices()}.
     *
     * @return {@code true} if the Docker socket should be mounted
     */
    private boolean shouldBindDockerSocket() {
        return dockerSocketOverride != null ? dockerSocketOverride : isDockerSocketRequiredByServices();
    }

    /**
     * Returns whether any currently enabled service configuration needs access to the Docker socket
     * (see {@link io.floci.testcontainers.config.services.AbstractServiceConfig#requiresDockerSocket()}).
     *
     * @return {@code true} if at least one enabled service requires the Docker socket
     */
    private boolean isDockerSocketRequiredByServices() {
        return serviceConfigAccessors.stream().anyMatch(accessor -> accessor.get().requiresDockerSocket());
    }

    /**
     * Returns the binding configuration for the Docker socket, if it is mounted into the container.
     *
     * @return an {@link Optional} containing the binding configuration, or {@link Optional#empty()} if not mounted
     */
    private Optional<Bind> findDockerSocketBinding() {
        return getBinds().stream().filter(b -> DOCKER_SOCKET_PATH.equals(b.getVolume().getPath())).findFirst();
    }

    private static String uniqueShortId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    /**
     * A getter/setter pair for one of the AWS service configuration fields, allowing the
     * immutable configuration instance held by that field to be read and replaced generically
     * (e.g. to disable every service via {@link #disableAllServices()}).
     *
     * @param getter reads the current configuration value of the field
     * @param setter replaces the field with a new configuration value
     */
    private record ServiceConfigAccessor<T extends AbstractServiceConfig<?>>(Supplier<T> getter, Consumer<T> setter) {

        @SuppressWarnings("unchecked")
        void disable() {
            setter.accept((T) get().toBuilder().enabled(false).build());
        }

        public T get() {
            return getter.get();
        }
    }
}
