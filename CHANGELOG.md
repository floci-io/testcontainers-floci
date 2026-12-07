# Changelog

## [1.17.0](https://github.com/floci-io/testcontainers-floci/compare/v1.16.0...v1.17.0) (2026-12-07)


### Features

* add Aurora DSQL service support ([02db92f](https://github.com/floci-io/testcontainers-floci/commit/02db92fe763668466377b04fdb2378f6e23cf323))
* add EC2 Instance Connect service support ([896f44b](https://github.com/floci-io/testcontainers-floci/commit/896f44b6136cd67ee483111560c4567dc8498c12))
* add EventBridge V2 service support ([52855ec](https://github.com/floci-io/testcontainers-floci/commit/52855ecce063ef1be3faa6e17da033cfa6bcbe69))
* add Payment Cryptography service support ([b0a6ded](https://github.com/floci-io/testcontainers-floci/commit/b0a6ded89012fb9514fbda98216759c5ed0b6a76))
* add QuickSight service support ([6fbd612](https://github.com/floci-io/testcontainers-floci/commit/6fbd6123ba1199144434d2165056f53b5f1ee03b))
* add Resource Groups service support ([ad40785](https://github.com/floci-io/testcontainers-floci/commit/ad40785374d66a0387889de83e36c4ee2a3c5a6c))
* add Signer service support ([f85b84e](https://github.com/floci-io/testcontainers-floci/commit/f85b84e08711fc9847c0f7eda3dd003cefe4c360))
* add X-Ray service support ([68ca4ff](https://github.com/floci-io/testcontainers-floci/commit/68ca4ff1ce2d184ef6da8e5ee0f6ff138c9a1207))
* **applicationautoscaling:** add scheduledActionIntervalSeconds config property ([74f03fb](https://github.com/floci-io/testcontainers-floci/commit/74f03fbbbca0790a2c17947133baeb6e3d04213b))
* **bedrock-runtime:** add proxyErrorBodyTimeoutMillis config property ([5cbe64b](https://github.com/floci-io/testcontainers-floci/commit/5cbe64ba4128f7e2b29c5935c5ed521a5a9bbdc1))
* **codeartifact:** add cargoImage config property ([3a0957a](https://github.com/floci-io/testcontainers-floci/commit/3a0957a1f463432c34822a4816f3f62eec2cc32f))
* **codepipeline:** add workerPollIntervalMs config property ([1408075](https://github.com/floci-io/testcontainers-floci/commit/1408075475d5e5277a2bdd8d8d5b0a446354feef))
* **cognito:** add googleIssuer config property ([bb8304d](https://github.com/floci-io/testcontainers-floci/commit/bb8304dfa710a59e40713300e260b3f15304390c))
* **dynamodb:** add latestRestorableLagSeconds config property ([f984e3d](https://github.com/floci-io/testcontainers-floci/commit/f984e3dfcabb48fca6a7a9d88924a5cf1a813650))
* **ec2:** add managedPrefixListCatalogPath, enforceVcpuQuotas, publicIpFromServiceNetwork, mockPublicAddresses and mockPublicAddress config properties ([a33049a](https://github.com/floci-io/testcontainers-floci/commit/a33049a76fc2f85d88091c747df0d14fc56ddf5c))
* **ecs:** add dynamicAwsvpcHostPorts, hostPortBindAddress and allowPrivilegedContainers config properties ([1973855](https://github.com/floci-io/testcontainers-floci/commit/19738555cf5d9cceab4256f796b5c2e82609502e))
* **eks:** add nodeInstanceType and endpointHost config properties ([71acf63](https://github.com/floci-io/testcontainers-floci/commit/71acf63d1670c888c96bc365396f4234f0e4623b))
* **elbv2:** add backendKeepAlive and backendKeepAliveTimeoutSeconds config properties ([8e4240e](https://github.com/floci-io/testcontainers-floci/commit/8e4240e02aef5a6625c394d7e7cef1422025b9a8))
* **emr:** add step lifecycle, docker runner mode and YARN config properties ([af23bfd](https://github.com/floci-io/testcontainers-floci/commit/af23bfd685f9ee0846cb76822375e11ec057f079))
* **emrserverless:** add job run duration, docker runner mode and executor config properties ([69e1962](https://github.com/floci-io/testcontainers-floci/commit/69e1962e99c69b14f5fa63c7ae6205b0d0026ff7))
* **kinesis:** add creatingDelayMillis and updatingDelayMillis config properties ([3d3b5a4](https://github.com/floci-io/testcontainers-floci/commit/3d3b5a4a44e72cbebec1c7c4fc543dd8e0c71917))
* **lambda:** add reconcileContainersOnStartup, initTimeoutSeconds, containerDrainTimeoutSeconds and reactiveS3Sync config properties ([948afca](https://github.com/floci-io/testcontainers-floci/commit/948afca68439b81a317a0f80ab7759e83f8ee1ee))
* **msk:** add scramReconciliationIntervalMs config property ([75808ad](https://github.com/floci-io/testcontainers-floci/commit/75808ad55bf65e87a00751307cbf982e4f335dbb))
* **mwaa:** update supportedVersions default to every Airflow 2.x version MWAA offers ([391d8d0](https://github.com/floci-io/testcontainers-floci/commit/391d8d0edfe9bac2338d400998cfcdf4360e02a9))
* **rds:** add exportStagingBucket config property ([e98d7af](https://github.com/floci-io/testcontainers-floci/commit/e98d7af04b8bb91cd932d38c15712bea2b281389))
* **redshift-serverless:** add snapshot expiration, snapshot copy and scheduled action config properties ([22c4afa](https://github.com/floci-io/testcontainers-floci/commit/22c4afa6ba5d63155a0e5169dd3c7c36ddd69b26))
* **redshift:** add snapshot, metrics and scheduled action config properties and update proxyMaxConnections default to 2000 ([03c4593](https://github.com/floci-io/testcontainers-floci/commit/03c4593ac0c9972573107ea12cf7c006453cb3ec))
* **route53:** return default nameservers as Optional ([d18fd79](https://github.com/floci-io/testcontainers-floci/commit/d18fd79268f8256c03aaf955ff67f29a54e8e962))
* **s3:** add restoreCompletionDelaySeconds config property ([7ba9bea](https://github.com/floci-io/testcontainers-floci/commit/7ba9bea23220dfb7c43e0f83dacc68539cefcb5a))
* **servicequotas:** add standardOnDemandVcpus config property ([664527e](https://github.com/floci-io/testcontainers-floci/commit/664527ec2a04db5ee2be0fdb609aebfc4bfbd1fa))
* **sqs:** add cloudwatchMetricsEnabled and endpointStrategy config properties ([4363605](https://github.com/floci-io/testcontainers-floci/commit/4363605484a6523fa371bc4d8943aa20d4fd8fd3))
* **tls:** add extraCaPath config property ([6cd3b6b](https://github.com/floci-io/testcontainers-floci/commit/6cd3b6bdd831aa42c781be6cd81fcd19af7f7d49))


### Bug Fixes

* **mwaa:** only set supported versions when explicitly configured ([735616e](https://github.com/floci-io/testcontainers-floci/commit/735616e39e48f228b8573c6b57e37d71cb40b329))


### Documentation

* point the AWS migration process at Floci's io.floci.aws package ([6ca5734](https://github.com/floci-io/testcontainers-floci/commit/6ca57341f59d9e1f2f989df157c1f0123fe8141d))
* **protocols:** describe how unclaimed requests are handled without strict claiming ([6e17bfd](https://github.com/floci-io/testcontainers-floci/commit/6e17bfdccd3144731948eab570cf38d708bd46aa))

## [1.16.0](https://github.com/floci-io/testcontainers-floci/compare/v1.15.0...v1.16.0) (2026-10-18)


### Features

* add Account Management service support ([32d3314](https://github.com/floci-io/testcontainers-floci/commit/32d3314b2f7924007e83d53f0bf43978a57a3cc8))
* add AppIntegrations service support ([aa1815b](https://github.com/floci-io/testcontainers-floci/commit/aa1815ba914ff1f26975958a4d50c8df0dcec8ab))
* add AWS Marketplace service support ([be7a091](https://github.com/floci-io/testcontainers-floci/commit/be7a0918b08f20f497f29ec0e4d5575711909fa2))
* add BCM Pricing Calculator service support ([f69da8f](https://github.com/floci-io/testcontainers-floci/commit/f69da8f5265b9b0628987b486ac8badf276ad280))
* add Bedrock service support ([e9b4532](https://github.com/floci-io/testcontainers-floci/commit/e9b4532dad35a395dec177140ed1a8a9ff8e8d3e))
* add Budgets service support ([90031ab](https://github.com/floci-io/testcontainers-floci/commit/90031ab49d95b6661507505f73ac900822fb044d))
* add Classic ELB service support ([4e8d94f](https://github.com/floci-io/testcontainers-floci/commit/4e8d94ff41ac39d48a154a3387aed9e8d4fa69fe))
* add CodeArtifact service support ([14529bc](https://github.com/floci-io/testcontainers-floci/commit/14529bc7847eaabe08684685a89661ef200e84d8))
* add Cognito Identity service support ([ac865da](https://github.com/floci-io/testcontainers-floci/commit/ac865da5425214b28322e241708171594cf70deb))
* add Control Catalog service support ([c85a0e1](https://github.com/floci-io/testcontainers-floci/commit/c85a0e1d3c6b189fab78bee8fe87f8dd039faaf8))
* add DataSync service support ([1c4ee16](https://github.com/floci-io/testcontainers-floci/commit/1c4ee16d325aa79778a4fc98fe46fe63a812f727))
* add Detective service support ([097a9ff](https://github.com/floci-io/testcontainers-floci/commit/097a9ffd333e32bf5c4a1e5f53d68a2b6d2fbb0e))
* add DLM (Data Lifecycle Manager) service support ([58b06f7](https://github.com/floci-io/testcontainers-floci/commit/58b06f7cc33005f68bd9244cb1840ed356559b52))
* add DMS (Database Migration Service) service support ([4e3ba8b](https://github.com/floci-io/testcontainers-floci/commit/4e3ba8b2f7db113b679b3bdb85516385857ed23c))
* add Global Accelerator service support ([0eb095c](https://github.com/floci-io/testcontainers-floci/commit/0eb095c6c1f8bcac7ad362ec8c67a3acee3c9ae8))
* add IAM Access Analyzer service support ([7587731](https://github.com/floci-io/testcontainers-floci/commit/75877312cfc9272a7663ee373a044c1c60512f94))
* add Identity Store service support ([fcd82c5](https://github.com/floci-io/testcontainers-floci/commit/fcd82c54d03870f94605d7cf878b2f228706a8ba))
* add Inspector service support ([297c259](https://github.com/floci-io/testcontainers-floci/commit/297c25960812185304b9a2cf3dcccfed66cc38af))
* add Macie service support ([548ac11](https://github.com/floci-io/testcontainers-floci/commit/548ac11896ce91f0d3f54b949e1301c55f4d8e6e))
* add NetworkConfig with security-group enforcement settings ([37a74a7](https://github.com/floci-io/testcontainers-floci/commit/37a74a746b948c2256b8e44d17a09641fd150c4e))
* add OAM service support ([26a982d](https://github.com/floci-io/testcontainers-floci/commit/26a982dc846826d9efef3cbe54f7a55727f0666c))
* add PartitionsConfig for AWS partition settings ([04cdbee](https://github.com/floci-io/testcontainers-floci/commit/04cdbeeffb545b0e9adf0b46aefe3b1b42bcd4c8))
* add Redshift Data API service support ([535189d](https://github.com/floci-io/testcontainers-floci/commit/535189d96872317c71ce622290169c64516f7df6))
* add Redshift Serverless service support ([26f02d4](https://github.com/floci-io/testcontainers-floci/commit/26f02d4ebdd19491f33983d59b1217456e8b6f58))
* add SageMaker service support ([48ddf51](https://github.com/floci-io/testcontainers-floci/commit/48ddf512b05c957c89c36b53f7036382a7d51d5f))
* add Security Hub service support ([7205ca6](https://github.com/floci-io/testcontainers-floci/commit/7205ca6b7cc64904e87dc0a4674634467f83e184))
* add SSO OIDC service support ([b45aab7](https://github.com/floci-io/testcontainers-floci/commit/b45aab731f725dd7e941d7ddf32fa6c5d0016615))
* add Timestream for InfluxDB service support ([064f973](https://github.com/floci-io/testcontainers-floci/commit/064f9738e92c33e53717ce23788372618365076e))
* add Translate service support ([d978ba3](https://github.com/floci-io/testcontainers-floci/commit/d978ba30550fd45674a4f2867189b0c996435580))
* add Verified Permissions service support ([73e705e](https://github.com/floci-io/testcontainers-floci/commit/73e705e27fe266bae4b9901a6bf3fdf3f437b6b5))
* **amazonmq:** add amqpHostPortRange and consoleHostPortRange config properties ([47cc894](https://github.com/floci-io/testcontainers-floci/commit/47cc8940198f4a9aca390cac3ba11f7992a6531b))
* **amazonmq:** update amqp and console host ports count default to 10 ([d141bf6](https://github.com/floci-io/testcontainers-floci/commit/d141bf6ca8e4d44663c0035dc7a04625d3196187))
* **apigateway:** add VTL execution limit config properties ([67059b1](https://github.com/floci-io/testcontainers-floci/commit/67059b1c734f90bb108d0b3d2a4b01607ae39252))
* **appsync:** add VTL limit, GraphQL sidecar and APPSYNC_JS runtime config properties ([b45ca35](https://github.com/floci-io/testcontainers-floci/commit/b45ca35a659475dca6c5a635feb71da3f7049163))
* **bedrockagentcore:** add harnessEchoPrefix and harnessEmptyReply config properties ([a7b60f3](https://github.com/floci-io/testcontainers-floci/commit/a7b60f30d090f97041834d0a94de6ba366e8bd07))
* **cloudcontrol:** add createWorkerThreads and createQueueCapacity config properties ([0a78e5a](https://github.com/floci-io/testcontainers-floci/commit/0a78e5a61026e3db6a69f5d4d4f5dcc8774a7789))
* **cloudformation:** add allowStubUnsupportedResourceTypes config property ([b41eef9](https://github.com/floci-io/testcontainers-floci/commit/b41eef9935f8d15817e02d24ef096e875c9fd4d4))
* **cloudfront:** make domainSuffix optional ([71bb299](https://github.com/floci-io/testcontainers-floci/commit/71bb2997c38c7bfd1564aa0f45032e8fcb83d748))
* **cloudwatchlogs:** add maxStoredEvents config property ([f210325](https://github.com/floci-io/testcontainers-floci/commit/f2103259bf0db3f0338ba544949a34ae63634518))
* **codeartifact:** add nugetImage config property ([c89b98f](https://github.com/floci-io/testcontainers-floci/commit/c89b98f610646e6ad694adb8face0286ae4a3e0e))
* **codepipeline:** add sourcePollIntervalMs config property ([8e52900](https://github.com/floci-io/testcontainers-floci/commit/8e529006fd6fa8efe4db8b929105b90acfd67aa5))
* **cognito:** add enforceTokenValidityLimits config property ([7c820bd](https://github.com/floci-io/testcontainers-floci/commit/7c820bd9b38dfa8e1bd6ba4a9065798ff4bb0d54))
* **dynamodb:** add vector index timing and DynamoDB Local backend config properties ([d2c0754](https://github.com/floci-io/testcontainers-floci/commit/d2c0754d18557acddaec0010e325b5481df75480))
* **ec2:** add image catalog, volume, resource limit and VPC network config properties ([4668565](https://github.com/floci-io/testcontainers-floci/commit/4668565ca47d05767d43f9c9e2367b14962bdc23))
* **ecr:** add tlsUri and preferLocalImages config properties ([860dc46](https://github.com/floci-io/testcontainers-floci/commit/860dc462d7623ac6c486a1b319f1b68e4f7575f5))
* **ecs:** add host volume, image pull, reconcile and task-role credential config properties ([073fe3a](https://github.com/floci-io/testcontainers-floci/commit/073fe3a74fd9e91df9e32d0ccecaeb74f4778b21))
* **eks:** add defaultStorageClass config property ([b3112f0](https://github.com/floci-io/testcontainers-floci/commit/b3112f07ac5939b24e980b1c4a98a35a3d02b634))
* **eks:** add resource limit, image template, IMDS, IRSA, pod identity, DNS and route config properties ([30b617c](https://github.com/floci-io/testcontainers-floci/commit/30b617c73f9d4cec0ef75b90a4e0accfe222dc7e))
* **firehose:** add stagingBucket config property ([6f38f1b](https://github.com/floci-io/testcontainers-floci/commit/6f38f1bf03ddfee22afd46b343c508911519296c))
* **firehose:** update tickIntervalSeconds default to 1 ([297ba94](https://github.com/floci-io/testcontainers-floci/commit/297ba948d6fce71b139cd24923dcac7e9f82c875))
* **glue:** add jobRunDurationSeconds and crawlerRunDurationSeconds config properties ([9b37217](https://github.com/floci-io/testcontainers-floci/commit/9b3721739261c5b3414c992b6ac2b94db0595e4a))
* **init-hooks:** add dir config property ([046347c](https://github.com/floci-io/testcontainers-floci/commit/046347c44ce2467d1236f59dc81b0293612edfef))
* **iot:** add ruleSqlStrict, endpointAddress and mqttTlsPort config properties ([98374ae](https://github.com/floci-io/testcontainers-floci/commit/98374ae2bfbcf909e7fbf8af77dac3a6bebf72e1))
* **kinesis:** add listShardsNextTokenTtlMillis config property ([18a9c5b](https://github.com/floci-io/testcontainers-floci/commit/18a9c5bc64664194a451828f26f317312dcad763))
* **lambda:** add runtimeImages, durableSweepEnabled and durableSweepIntervalSeconds config properties ([24061ac](https://github.com/floci-io/testcontainers-floci/commit/24061acedbbb6c82fc5a9e58f6ae2900529d07d4))
* **lambda:** add warm pool, async retry, architecture and layer config properties ([6da581f](https://github.com/floci-io/testcontainers-floci/commit/6da581f7ef4f5a3fe92050e9118d8bcc78a87762))
* **msk:** add bootstrapHostname config property ([60b9224](https://github.com/floci-io/testcontainers-floci/commit/60b92246d7f466a18dfb2049069daa8d38a0dc20))
* **opensearch:** add dataVolume config property ([9fd080b](https://github.com/floci-io/testcontainers-floci/commit/9fd080b3eb8d2e8ee06e284f3e232144a051c3d2))
* **pipes:** add Kafka REST bridge config properties ([1c38a75](https://github.com/floci-io/testcontainers-floci/commit/1c38a75a5e1770603efcfa74e58d7ad1e594d936))
* **pipes:** update kafkaRestBridgeHostPortsCount default to 10 ([14769f9](https://github.com/floci-io/testcontainers-floci/commit/14769f9af7eae57b2bc514daf9edee6c168e1bb5))
* **rds-data:** add databaseResumingExceptionEnabled config property ([8adce75](https://github.com/floci-io/testcontainers-floci/commit/8adce75711a4fe880460e3cf5845b04583c73519))
* **rds:** add SQL Server image, IAM token binding, proxy bound and Aurora auto-pause config properties ([3a12b29](https://github.com/floci-io/testcontainers-floci/commit/3a12b2918e429cafd909fa2d3ea0438f1bb9037a))
* **redshift-data:** add maxConcurrentStatements, queueCapacity and shutdownTimeoutSeconds config properties ([77e4aec](https://github.com/floci-io/testcontainers-floci/commit/77e4aec0c26f703e0b6fcab510224389093ffe87))
* **redshift:** add spectrumMaxRows config property ([e272ab6](https://github.com/floci-io/testcontainers-floci/commit/e272ab68da016511fc0d645b82710c9474e0a3cb))
* **redshift:** add zero-ETL poll interval, credential duration and proxy bound config properties ([d3f181e](https://github.com/floci-io/testcontainers-floci/commit/d3f181ed69b6296b1092c478aa9d9d123029ca9c))
* **route53:** add vpcAssociationControlPlaneDelayMs config property ([705863b](https://github.com/floci-io/testcontainers-floci/commit/705863b35a809160ad84a843b9d7f0229d7667f2))
* **s3:** add lifecycleSweepEnabled and lifecycleSweepIntervalSeconds config properties ([78f1255](https://github.com/floci-io/testcontainers-floci/commit/78f12553eb1ca028b99bd3a624057a8b1be0db38))
* **secretsmanager:** add scheduledRotationEnabled and rotationTickSeconds config properties ([780eee6](https://github.com/floci-io/testcontainers-floci/commit/780eee6e77133c5ba1b3a50c8fe2cf555f646e4f))
* **security:** add allowPrivateJwtTargets and allowUnsafeNetworkExposure config properties ([61b57ce](https://github.com/floci-io/testcontainers-floci/commit/61b57ce5edf242091145b795f8ee26611b2891f8))
* **sqs:** add receiptHandleSecret config property ([37884c2](https://github.com/floci-io/testcontainers-floci/commit/37884c27f635ebefca2bf276869829e1cf8d607a))
* **stepfunctions:** add maxWaitSeconds config property ([060a0ef](https://github.com/floci-io/testcontainers-floci/commit/060a0ef3fbd57c15e92badaa2431c5af79336224))
* **timestreaminfluxdb:** update hostPortsCount default to 10 ([a9ccc4b](https://github.com/floci-io/testcontainers-floci/commit/a9ccc4b6166e5dc7776e657507e8891fcd265ae8))


### Bug Fixes

* **batch:** require the Docker socket only in the docker runner mode ([67573c6](https://github.com/floci-io/testcontainers-floci/commit/67573c6c2370d508d0e69969ab30aba8a45d6467))
* **controltower:** create a landing zone in ControlTowerServiceTest ([fbd3d37](https://github.com/floci-io/testcontainers-floci/commit/fbd3d373a59403b34432dfe6b918e109fc837754))
* create a real Secrets Manager secret in RdsDataServiceTest ([4cea609](https://github.com/floci-io/testcontainers-floci/commit/4cea60985a33880323f6c8becfd9d766fff9a97b))
* **eks:** make EksServiceTest's bearer token pass Floci's IAM auth webhook ([2482689](https://github.com/floci-io/testcontainers-floci/commit/248268975239f0b4543d306c3d129363f2338ee3))
* **iot:** expose mqttTlsPort only while TLS is enabled ([6425aeb](https://github.com/floci-io/testcontainers-floci/commit/6425aeb77d36079cbfe99cb881a2b34a9b8b5197))
* **lambda:** emit ecrBaseUri as FLOCI_SERVICES_LAMBDA_ECR_BASE_URI ([bb89eb0](https://github.com/floci-io/testcontainers-floci/commit/bb89eb025e95014fb5f3a9365a5db51ab541c003))
* **protocols:** emit maxRequestSize as FLOCI_PROTOCOLS_MAX_REQUEST_SIZE ([f35c090](https://github.com/floci-io/testcontainers-floci/commit/f35c09098a6c5b720b4fe84160df2b1369800ebb))
* Reap Floci child resources ([48cefa4](https://github.com/floci-io/testcontainers-floci/commit/48cefa44938112701a2e310290d7da60af5e0c31))


### Documentation

* **agents:** add step to re-check disabled tests during Floci migration ([58be08b](https://github.com/floci-io/testcontainers-floci/commit/58be08b3b28bde3bf79b09bfb835c00133b5c99a))
* **agents:** document the Floci config migration process ([c6d0c5f](https://github.com/floci-io/testcontainers-floci/commit/c6d0c5faa3a8c4e453d9a639f8cb6cff9b00bf1d))
* **agents:** reinforce no AI attribution trailers in commits/PRs ([dad8724](https://github.com/floci-io/testcontainers-floci/commit/dad87242cd3469cde78f740cadeb2fc17c9426b6))
* align Lambda, MWAA, CloudFront and TLS javadoc with Floci ([766e09f](https://github.com/floci-io/testcontainers-floci/commit/766e09fc6f04dca16eae229205197e2dfca307be))
* describe aspect-based structure of config tests in AGENTS.md ([f4a9313](https://github.com/floci-io/testcontainers-floci/commit/f4a931302a99fd9ef4002d0a0384519bf33e4a49))
* ignore UiServiceConfig in Floci config migration ([347a531](https://github.com/floci-io/testcontainers-floci/commit/347a531dfb57adac9e576c2c94ebadca6b2854a6))
* **partitions:** align strict javadoc example with Floci ([954b13a](https://github.com/floci-io/testcontainers-floci/commit/954b13a32f085e74ff46230dcb8018a816aa313b))
* **protocols:** document maxRequestSize in megabytes, not bytes ([bc16acb](https://github.com/floci-io/testcontainers-floci/commit/bc16acb98c22cdb552d94c2936737845d85d24f8))

## [1.15.0](https://github.com/floci-io/testcontainers-floci/compare/v1.14.0...v1.15.0) (2026-09-01)


### Features

* add APS (Prometheus) service support ([e842869](https://github.com/floci-io/testcontainers-floci/commit/e842869568bc7d7a00296a1ecf0fc579f151b447))
* add CodeGuru Reviewer service support ([594b858](https://github.com/floci-io/testcontainers-floci/commit/594b858db74a356f35a21bc4a5e1beb8422af784))
* add Comprehend service support ([3f663f5](https://github.com/floci-io/testcontainers-floci/commit/3f663f53ad53cf4b10af4bada1ed1bed8a184136))
* add Connect service support ([446e37c](https://github.com/floci-io/testcontainers-floci/commit/446e37cc8e6a31b5469cc284d45c97cd96d687ec))
* add Control Tower service support ([0e0fc72](https://github.com/floci-io/testcontainers-floci/commit/0e0fc72fbf779d5bb54909aca6ca8fd8c3399f50))
* add EFS service support ([8e816db](https://github.com/floci-io/testcontainers-floci/commit/8e816db6c10710ef3321feced8cc378fb8f52864))
* add EMR Serverless service support ([4ea48e7](https://github.com/floci-io/testcontainers-floci/commit/4ea48e7bec7f50cd93f84621aecd268bbda1ef39))
* add FIS service support ([e6ee53f](https://github.com/floci-io/testcontainers-floci/commit/e6ee53f1a5ac93472c3f506ea30923224fc04655))
* add Lake Formation service support ([59fcf0a](https://github.com/floci-io/testcontainers-floci/commit/59fcf0abb0610a56576ea8048408718c2e2db608))
* add Lambda containerNamePrefix config property ([9dccbf0](https://github.com/floci-io/testcontainers-floci/commit/9dccbf04026636b10aa3de71d7753bc0643a34ce))
* add Network Firewall service support ([a1fd9d6](https://github.com/floci-io/testcontainers-floci/commit/a1fd9d63189697b200089c5ca809a2be4066e06a))
* add Organizations service support ([7551489](https://github.com/floci-io/testcontainers-floci/commit/755148919e6f2520245a5b16506aabcc10c668f7))
* add RAM service support ([bd71c02](https://github.com/floci-io/testcontainers-floci/commit/bd71c0263690cae68a21d060e114d42b9fcd477f))
* add Redshift service support ([e1829bb](https://github.com/floci-io/testcontainers-floci/commit/e1829bb2e4a1a48956ac213a2853e0833d99598f))
* add Rekognition service support ([71b0f4e](https://github.com/floci-io/testcontainers-floci/commit/71b0f4e0f3f168d46895005772ac7d3c9ab00315))
* add Resource Explorer v2 service support ([be6a17b](https://github.com/floci-io/testcontainers-floci/commit/be6a17b8e3fb32b91bd9661db6fd7a1c190ac147))
* add Route 53 Resolver service support ([a323d78](https://github.com/floci-io/testcontainers-floci/commit/a323d7822fdfb8ff5c72367ab79fe272a604ca0f))
* add Service Catalog service support ([33dd656](https://github.com/floci-io/testcontainers-floci/commit/33dd65658421273c71caabdf08a6a17ff48389d8))
* add Service Quotas service support ([12de704](https://github.com/floci-io/testcontainers-floci/commit/12de70448f01b1f25cd8ae8075f7622bf6142912))
* add SSO Admin service support ([9a1e141](https://github.com/floci-io/testcontainers-floci/commit/9a1e14113828fac7b5ddc7ec31b4e8412b53d228))
* **ai:** add aiMockConfigFile config property to FlociContainer ([52df3a3](https://github.com/floci-io/testcontainers-floci/commit/52df3a314deb1a900c6fb24396dba8665b24c030))
* **cloudformation:** add allowStubLambdaCode config property ([9aeba3e](https://github.com/floci-io/testcontainers-floci/commit/9aeba3e0bbe86ef75bdedc2ef7fd67015652c7e8))
* **ec2:** add containerIpsRoutable config property ([75b8c15](https://github.com/floci-io/testcontainers-floci/commit/75b8c15f448b6cc3fd3a9f165239bd9132baf6b7))
* **elasticache:** add clusterAnnounceHostname config property ([9f427f3](https://github.com/floci-io/testcontainers-floci/commit/9f427f350275d93106e72af285f9c0af33f51880))
* **s3:** add globalBucketNamespace config property ([47b5475](https://github.com/floci-io/testcontainers-floci/commit/47b54753ef41d77561512ce112108f61a785e733))
* **stepfunctions:** add mockConfig for Step Functions Local mock file ([b904907](https://github.com/floci-io/testcontainers-floci/commit/b9049071a37db3432116412f05f47be9283d8739))
* wire Transcribe service into FlociContainer ([ae5f2c2](https://github.com/floci-io/testcontainers-floci/commit/ae5f2c2aee72e7a2df62b1dca37d9c2cdcc11b81))


### Bug Fixes

* Added missing service config accessors for CloudFront and ConfigService ([fae4168](https://github.com/floci-io/testcontainers-floci/commit/fae41683d1fcffbc81c1d86a77d8c111f3d5e736))
* **lambda:** move Runtime API default port pool to 12000-12499 ([8d5dce3](https://github.com/floci-io/testcontainers-floci/commit/8d5dce317ac3f5ef8380cf9f8fe281af9a37b63f))
* mount Docker socket only when a service needs it ([7345355](https://github.com/floci-io/testcontainers-floci/commit/7345355b4d5285e41353106705bfb2c2c02bae06))
* **rds:** configure reachable endpoints ([70c23cb](https://github.com/floci-io/testcontainers-floci/commit/70c23cbabbab3e4ad2ae47b8b90f7395cc48f91e))
* update CODEOWNERS to include cfranzen ([1052ebd](https://github.com/floci-io/testcontainers-floci/commit/1052ebd55ab58ef846bd7f2baab7e4920ec0a4d0))


### Documentation

* add MAINTAINERS.md and CODEOWNERS ([09ce9b0](https://github.com/floci-io/testcontainers-floci/commit/09ce9b0cc09af636bc90f31b2ecd87d3f2c07e1c))

## [1.14.0](https://github.com/floci-io/testcontainers-floci/compare/v1.13.0...v1.14.0) (2026-08-18)


### Features

* **config:** Add AuthConfig and InitHooksConfig ([4c19515](https://github.com/floci-io/testcontainers-floci/commit/4c1951565e689394e44ebe6a83cfe6b42ba8cd9e))
* **config:** Add CloudHsmV2Config ([f148cc0](https://github.com/floci-io/testcontainers-floci/commit/f148cc05077d4c8e6c8b0263d5d16dda464870ce))
* **config:** Add dockerNetwork to MemoryDbConfig ([d549250](https://github.com/floci-io/testcontainers-floci/commit/d549250fa252981a8c430a02492ac4238181dd90))
* **config:** Add GuardDutyConfig ([7321281](https://github.com/floci-io/testcontainers-floci/commit/7321281a5b8eeb097c55c4dbae10be2a927cbe0d))
* **config:** Add maxRequestSize to ProtocolsConfig ([f10f5b6](https://github.com/floci-io/testcontainers-floci/commit/f10f5b620b22f71e01855645aab05e10674aed3b))
* **config:** Add tickIntervalSeconds and flushRecordCount to FirehoseConfig ([d36d6c1](https://github.com/floci-io/testcontainers-floci/commit/d36d6c18be9480de007a0bcfa290fe82a6c17f30))
* **config:** Add TranscribeConfig ([db0d7b6](https://github.com/floci-io/testcontainers-floci/commit/db0d7b607a11ca939d4d1388292fc3fd6e5304f6))
* **protocols:** Added support for configuration property rejectUnknownServiceScope ([5508f12](https://github.com/floci-io/testcontainers-floci/commit/5508f12b218b2b5c2517005693f6173bbfc064da))
* **services:** Add allowedPrivateOriginHosts option to CloudFront config ([5125cc4](https://github.com/floci-io/testcontainers-floci/commit/5125cc48e23fbd3638966d4bd0cbbc96a8cebad9))
* **services:** Add awsFaithfulPrivateIp to Ec2Config ([5c12650](https://github.com/floci-io/testcontainers-floci/commit/5c126500445c464cc66e9d34ab10302ff36a050e))
* **services:** Add Bedrock AgentCore and Bedrock AgentCore Control services ([5a38037](https://github.com/floci-io/testcontainers-floci/commit/5a38037c929cb482a8b7633b5a2daaa79687dcde))
* **services:** Add disableCni option to EKS config ([ae0ea8d](https://github.com/floci-io/testcontainers-floci/commit/ae0ea8d762edb6e3e0f2e5287f7af4dd7e6e7909))
* **services:** Add ecrBaseUri to LambdaConfig ([60428cf](https://github.com/floci-io/testcontainers-floci/commit/60428cf752aafb54ab9736d3420ff4cf5161eba8))
* **services:** Add extraHosts option to Lambda config ([e7ca206](https://github.com/floci-io/testcontainers-floci/commit/e7ca206ca8ee647551ccac53c142a3f708f87ec4))
* **services:** Add proxy backend options to Bedrock Runtime config ([da6342a](https://github.com/floci-io/testcontainers-floci/commit/da6342abbf9719abdb3f2e22c46af83ca4a917ca))
* **services:** Added accountAlias option to IAM config ([440530b](https://github.com/floci-io/testcontainers-floci/commit/440530bc2a5ee7c05cae70407c3a0e8a940378ea))
* **services:** Added allowPlaintextHttp option to Step Functions config ([1548273](https://github.com/floci-io/testcontainers-floci/commit/1548273f14b1c4044b9ec9c35ddf9b9d07b08a03))
* **services:** Added flushIntervalSeconds option to CloudTrail config ([ec92e66](https://github.com/floci-io/testcontainers-floci/commit/ec92e66f33e869da93ef2facf4aaa7599a7219a8))
* **services:** Added support for Application Auto Scaling ([2b0cb46](https://github.com/floci-io/testcontainers-floci/commit/2b0cb4662ddb867364051fda97257a5f8a8ef024))
* **services:** Added support for CloudWatch RUM (Real User Monitoring) ([6c3cae5](https://github.com/floci-io/testcontainers-floci/commit/6c3cae5b7e5f6df16a432b6e4496c58debd98acf))
* **services:** Added support for Kinesis Analytics (Managed Service for Apache Flink) ([9be7bcd](https://github.com/floci-io/testcontainers-floci/commit/9be7bcd1b7f6d715202d8b4e7a1cd28112133f10))
* **services:** Added support for MWAA (Managed Workflows for Apache Airflow) ([5dd5285](https://github.com/floci-io/testcontainers-floci/commit/5dd528592a19e9d498d47f654ad118069e6837be))
* **services:** Added support for S3 Tables ([cd5e426](https://github.com/floci-io/testcontainers-floci/commit/cd5e4267eca138bb14a8de87606e754f54839073))
* **services:** Added support for SWF (Simple Workflow Service) ([1c82e33](https://github.com/floci-io/testcontainers-floci/commit/1c82e33f8b26bb673759a9ef3a357497e1cd365a))
* **services:** Make RDS default DB images optional, add endpointHost option ([711d2b5](https://github.com/floci-io/testcontainers-floci/commit/711d2b50a191c6353326e80e3cffa49e62f33806))


### Bug Fixes

* **config:** Remove keepRunningOnShutdown from MwaaConfig ([3e173a3](https://github.com/floci-io/testcontainers-floci/commit/3e173a3069422efcd22a1f34061a772452b46bc6))
* **release:** Skip snapshot-bump PRs in release-please ([c0bfc99](https://github.com/floci-io/testcontainers-floci/commit/c0bfc99ebf979db336e46f6525adcf37776fc170))
* **release:** Skip snapshot-bump PRs in release-please ([c6e7344](https://github.com/floci-io/testcontainers-floci/commit/c6e734404ba90dee770f0510c56e361a08c70a93))
* **test:** Add required networkConfiguration to AgentCore runtime creation ([766c0c8](https://github.com/floci-io/testcontainers-floci/commit/766c0c889c726513a19fee3b6ef9b65ad93b73a7))


### Documentation

* **lambda:** Clarify awsConfigPath credential fallback behavior ([e13fa44](https://github.com/floci-io/testcontainers-floci/commit/e13fa4455e7b4e59774e78292b59b0450caabaa0))

## [1.13.0](https://github.com/floci-io/testcontainers-floci/compare/v1.12.0...v1.13.0) (2026-08-15)


### Features

* Stop Floci gracefully ([63ddc9b](https://github.com/floci-io/testcontainers-floci/commit/63ddc9b3b49c0fccacebea92c06094acb1714712))



## [1.12.0](https://github.com/floci-io/testcontainers-floci/compare/v1.11.0...v1.12.0) (2026-07-27)


### Bug Fixes

* **services:** Ensure multiple calls configuring the same service do not override each other. ([1485f4f](https://github.com/floci-io/testcontainers-floci/commit/1485f4f8e2b8a7be01b79fd6ae6b60edcc4dcd0c))


### Features

* **services:** Add method to disableAllServices() ([76bb830](https://github.com/floci-io/testcontainers-floci/commit/76bb830f073cda780ef3b96ea21f23d31e74554a))



## [1.11.0](https://github.com/floci-io/testcontainers-floci/compare/v1.10.0...v1.11.0) (2026-07-24)


### Bug Fixes

* clean up container-owned storage ([9262a0f](https://github.com/floci-io/testcontainers-floci/commit/9262a0fe31ee26ee7f4c32340b8c3b5d80e652aa))
* **lambda:** Fixed port selection in LambdaConfig tests as it conflicts with default MSK ports ([d4b228f](https://github.com/floci-io/testcontainers-floci/commit/d4b228febb1d950c5fe0f5789e49c423bcbfc1a1))
* **neptune:** Reduce default amount of Neptunes exposed ports to 10 (partial fix for [#250](https://github.com/floci-io/testcontainers-floci/issues/250)) ([3344f44](https://github.com/floci-io/testcontainers-floci/commit/3344f44342f50507c4f7e641ce15759029782d24))


### Features

* **appsync:** Added support for configuration properties schemaWorkerThreads and schemaWorkerShutdownTimeoutSeconds ([d3157b4](https://github.com/floci-io/testcontainers-floci/commit/d3157b465d8af78b60679b15ff1325329ca7c884))
* **cloudwatch:** Added support for configuration property queryCompletionDelayMs ([7004a58](https://github.com/floci-io/testcontainers-floci/commit/7004a58378d8cd2dd2d0f74d83344ac3ed5cebfa))
* **ec2:** Added support for publishing security-group ports ([6111fa6](https://github.com/floci-io/testcontainers-floci/commit/6111fa663826ec2a6d447188ed1e777fe2476997))
* **eks:** Added support for configuration property ecrRegistryMirror ([920bbe9](https://github.com/floci-io/testcontainers-floci/commit/920bbe97b9b8c967c609683e6952a69c05a38806))
* **msk:** Added support for Kafka port range in MSK service config ([1645c2e](https://github.com/floci-io/testcontainers-floci/commit/1645c2eb2c0a3d59700b12e529cda813a014e6ee))
* **neptune:** Added support for Neo4j config in Neptune ([54904b2](https://github.com/floci-io/testcontainers-floci/commit/54904b2a225a1ab2f4c0bc20077485c12ebf7de3))
* **protocols:** Added support for Floci's protocols configuration ([79e87d5](https://github.com/floci-io/testcontainers-floci/commit/79e87d5f65b8f3bc1bc4aa5059a6f7474bc0eeb0))
* **rds:** Added mock-support for RDS service ([4d69278](https://github.com/floci-io/testcontainers-floci/commit/4d692786ac092aea14320d48a0dabe7480c42624))
* **s3:** Added support for S3 enforce auth configuration ([5169524](https://github.com/floci-io/testcontainers-floci/commit/5169524f296d9094b10668148cfb06b46d264f38))
* **security:** Added support for config option corsAllowPrivateNetwork ([5474ac1](https://github.com/floci-io/testcontainers-floci/commit/5474ac1b0cc8c40cfad9e23cac3e08fd8028c4af))
* **services:** Added support for IoT Core (+ MQTT), IoT Data Plane, Lightsail, Cloud Control, S3 Vectors, Elastic Beanstalk, CodePipeline, Amazon MQ and MemoryDB ([b2d9fd8](https://github.com/floci-io/testcontainers-floci/commit/b2d9fd89402edd8c24a8ddb55131c5ee6af54241))
* **tls:** Added support for configuration property awsHttpsPort ([52bd8ba](https://github.com/floci-io/testcontainers-floci/commit/52bd8ba689d886c561852ad778af3deee72edb1b))



## [1.10.0](https://github.com/floci-io/testcontainers-floci/compare/v1.9.0...v1.10.0) (2026-06-19)


### Features

* **iam:** Added support for IAM property seedDeployerPrincipal ([932676d](https://github.com/floci-io/testcontainers-floci/commit/932676dd6647203b54d91ee72540f227f05b0707))
* **services:** Added support for AWS Batch, DocumentDB, EMR, RDS Data and WAV V2. ([c7f7f04](https://github.com/floci-io/testcontainers-floci/commit/c7f7f04e873f193f8f327479cda25ab3a1c34a10))
* **sqs:** Changed default value of SQS maxMessageSize to 1048576 ([22b89b4](https://github.com/floci-io/testcontainers-floci/commit/22b89b44b5ee92beedba890fd8896cf6ec4f5d04))



## [1.9.0](https://github.com/floci-io/testcontainers-floci/compare/v1.8.0...v1.9.0) (2026-06-18)


### Features

* **cloudmap:** added support for AWS CloudMap ([64f41ac](https://github.com/floci-io/testcontainers-floci/commit/64f41ace0d9d4eec2582bcb94c8f340b997263a0))
* **cloudtrail:** added support for AWS CloudTrail ([7b2f67b](https://github.com/floci-io/testcontainers-floci/commit/7b2f67b2d6d19cd3e1c6163e955ae3e2e040513a))
