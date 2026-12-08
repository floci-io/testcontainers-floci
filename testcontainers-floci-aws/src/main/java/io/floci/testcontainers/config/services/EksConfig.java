package io.floci.testcontainers.config.services;

import org.testcontainers.containers.Container;

import java.util.Optional;

/**
 * Configuration for EKS (Elastic Kubernetes Service)-specific container settings.
 *
 * <p>Instances are created via {@link Builder}:
 * <pre>{@code
 * EksConfig config = EksConfig.builder()
 *     .enabled(true)
 *     .mock(false)
 *     .provider("k3s")
 *     .apiServerPortRange(6500, 100)
 *     .disableCni(false)
 *     .build();
 * }</pre>
 */
public class EksConfig extends AbstractServiceConfig<EksConfig.Builder> {

    private static final boolean DEFAULT_MOCK = false;
    private static final String DEFAULT_PROVIDER = "k3s";
    private static final String DEFAULT_IMAGE = "rancher/k3s:latest";
    private static final int DEFAULT_API_SERVER_BASE_PORT = 6500;
    private static final int DEFAULT_API_SERVER_PORTS_COUNT = 10;
    private static final String DEFAULT_ENDPOINT_MODE = "host";
    private static final boolean DEFAULT_IAM_AUTH_WEBHOOK = true;
    private static final boolean DEFAULT_ECR_REGISTRY_MIRROR = true;
    private static final boolean DEFAULT_DISABLE_CNI = false;
    private static final boolean DEFAULT_DEFAULT_STORAGE_CLASS = false;
    private static final String DEFAULT_BLOCK_STORAGE_PROVISIONER_IMAGE = "rancher/local-path-provisioner:v0.0.35";
    private static final String DEFAULT_BLOCK_STORAGE_HELPER_IMAGE = "rancher/mirrored-library-busybox:1.37.0";
    private static final int DEFAULT_MAX_MEMORY_MIB = 0;
    private static final int DEFAULT_MAX_VCPUS = 0;
    private static final boolean DEFAULT_IMDS = false;
    private static final boolean DEFAULT_IMDS_POD_NETWORK = false;
    private static final boolean DEFAULT_VPC_POD_NETWORK = false;
    private static final int DEFAULT_VPC_POD_PREFIXES = 2;
    private static final boolean DEFAULT_IRSA_SIGNING_KEY = true;
    private static final boolean DEFAULT_POD_IDENTITY_WEBHOOK = true;
    private static final boolean DEFAULT_EMBEDDED_DNS = true;
    private static final boolean DEFAULT_VPC_ROUTE_PROGRAMMING = true;

    private final boolean mock;
    private final String provider;
    private final String defaultImage;
    private final int apiServerBasePort;
    private final int apiServerPortsCount;
    private final String dockerNetwork;
    private final String endpointMode;
    private final boolean iamAuthWebhook;
    private final boolean ecrRegistryMirror;
    private final boolean disableCni;
    private final boolean defaultStorageClass;
    private final String blockStorageProvisionerImage;
    private final String blockStorageHelperImage;
    private final int maxMemoryMib;
    private final int maxVcpus;
    private final String imageTemplate;
    private final boolean imds;
    private final boolean imdsPodNetwork;
    private final boolean vpcPodNetwork;
    private final int vpcPodPrefixes;
    private final boolean irsaSigningKey;
    private final boolean podIdentityWebhook;
    private final boolean embeddedDns;
    private final boolean vpcRouteProgramming;
    private final String nodeInstanceType;
    private final String endpointHost;

    private EksConfig(Builder builder) {
        super(builder);
        this.mock = builder.mock;
        this.provider = builder.provider;
        this.defaultImage = builder.defaultImage;
        this.apiServerBasePort = builder.apiServerBasePort;
        this.apiServerPortsCount = builder.apiServerPortsCount;
        this.dockerNetwork = builder.dockerNetwork;
        this.endpointMode = builder.endpointMode;
        this.iamAuthWebhook = builder.iamAuthWebhook;
        this.ecrRegistryMirror = builder.ecrRegistryMirror;
        this.disableCni = builder.disableCni;
        this.defaultStorageClass = builder.defaultStorageClass;
        this.blockStorageProvisionerImage = builder.blockStorageProvisionerImage;
        this.blockStorageHelperImage = builder.blockStorageHelperImage;
        this.maxMemoryMib = builder.maxMemoryMib;
        this.maxVcpus = builder.maxVcpus;
        this.imageTemplate = builder.imageTemplate;
        this.imds = builder.imds;
        this.imdsPodNetwork = builder.imdsPodNetwork;
        this.vpcPodNetwork = builder.vpcPodNetwork;
        this.vpcPodPrefixes = builder.vpcPodPrefixes;
        this.irsaSigningKey = builder.irsaSigningKey;
        this.podIdentityWebhook = builder.podIdentityWebhook;
        this.embeddedDns = builder.embeddedDns;
        this.vpcRouteProgramming = builder.vpcRouteProgramming;
        this.nodeInstanceType = builder.nodeInstanceType;
        this.endpointHost = builder.endpointHost;
    }

    /**
     * Returns a new {@link Builder} for this configuration.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns a new {@link Builder} for this configuration, initialized with the current
     * values of this instance.
     *
     * @return a new builder pre-populated with this configuration's values
     */
    @Override
    public Builder toBuilder() {
        return new Builder(this);
    }

    /**
     * Returns whether clusters go straight to ACTIVE without starting real Docker containers.
     *
     * @return {@code true} if mock mode is enabled
     */
    public boolean isMock() {
        return mock;
    }

    /**
     * Returns the Kubernetes provider used for EKS clusters.
     *
     * @return the provider name
     */
    public String getProvider() {
        return provider;
    }

    /**
     * Returns the default Docker image used for EKS (k3s) instances.
     *
     * @return the image name
     */
    public String getDefaultImage() {
        return defaultImage;
    }

    /**
     * Returns the base port for the EKS API server port range.
     *
     * @return the base port
     */
    public int getApiServerBasePort() {
        return apiServerBasePort;
    }

    /**
     * Returns the number of ports allocated for the EKS API server, starting from {@link #getApiServerBasePort()}.
     *
     * @return the number of API server ports
     */
    public int getApiServerPortsCount() {
        return apiServerPortsCount;
    }

    /**
     * Returns the maximum port for the EKS API server port range.
     *
     * @return the maximum port
     */
    public int getApiServerMaxPort() {
        return apiServerBasePort + apiServerPortsCount - 1;
    }

    /**
     * Returns the Docker network used for EKS containers, or {@code null} if not set.
     *
     * @return the Docker network name, or {@code null}
     */
    public String getDockerNetwork() {
        return dockerNetwork;
    }

    /**
     * Returns the endpoint mode used in {@code describe-cluster} responses.
     *
     * <ul>
     *   <li>{@code host} (default) — {@code https://localhost:<hostPort>}, reachable from the
     *       host so {@code kubectl}/{@code aws eks} work out of the box.</li>
     *   <li>{@code network} — the container DNS name {@code https://floci-eks-<name>:6443},
     *       reachable from other containers on the Docker network (pre-#1118 behaviour). Falls
     *       back to the host endpoint when Floci runs natively.</li>
     * </ul>
     *
     * @return the endpoint mode
     */
    public String getEndpointMode() {
        return endpointMode;
    }

    /**
     * Returns whether a token-authentication webhook is wired into k3s so that the bearer token
     * produced by {@code aws eks get-token} is validated by Floci and mapped to cluster-admin.
     *
     * @return {@code true} if the IAM auth webhook is enabled
     */
    public boolean isIamAuthWebhook() {
        return iamAuthWebhook;
    }

    /**
     * Returns whether each new k3s cluster gets a generated
     * {@code /etc/rancher/k3s/registries.yaml} that mirrors every ECR repository URI the
     * emulator can mint, and the cluster's and default account's registry hosts as AWS names them,
     * to the registry container's in-network endpoint, so pods can pull images pushed to Floci ECR
     * without any manual containerd configuration. Only takes effect when ECR is also enabled.
     *
     * @return {@code true} if the ECR registry mirror is enabled
     */
    public boolean isEcrRegistryMirror() {
        return ecrRegistryMirror;
    }

    /**
     * Returns whether k3s starts with {@code --flannel-backend=none --disable-network-policy
     * --disable-kube-proxy} instead of its bundled networking stack.
     *
     * <p>k3s's default flannel CNI and kube-proxy run embedded in the k3s server process itself
     * (not separate, killable DaemonSets), so a real CNI (e.g. Cilium) can only cleanly take over
     * if k3s never starts its own in the first place — there is no way to evict them after the
     * fact. CoreDNS, local-path-provisioner, and metrics-server are unaffected; they don't depend
     * on which CNI is in place.
     *
     * @return {@code true} if k3s's bundled CNI, network policy, and kube-proxy are disabled
     */
    public boolean isDisableCni() {
        return disableCni;
    }

    /**
     * Returns whether clusters keep k3s's bundled local-path provisioner and default StorageClass.
     *
     * <p>When {@code false} (the default), k3s starts with {@code --disable=local-storage}, so clusters
     * match AWS EKS by starting with no default StorageClass and no host-path provisioner. When
     * {@code true}, the bundled provisioner and default StorageClass are retained for local workloads that
     * rely on automatic volume binding without installing a CSI driver. Like {@link #isDisableCni()}, this
     * only takes effect at k3s startup.
     *
     * @return {@code true} if clusters keep k3s's bundled local-path provisioner and default StorageClass
     */
    public boolean isDefaultStorageClass() {
        return defaultStorageClass;
    }

    /**
     * Returns the local-path provisioner image that serves EKS Auto Mode block storage.
     *
     * @return the block storage provisioner image
     */
    public String getBlockStorageProvisionerImage() {
        return blockStorageProvisionerImage;
    }

    /**
     * Returns the image of the helper pods the block storage provisioner runs to create and remove volumes.
     *
     * @return the block storage helper image
     */
    public String getBlockStorageHelperImage() {
        return blockStorageHelperImage;
    }

    /**
     * Returns the optional memory ceiling, in MiB, of the single k3s node container.
     *
     * <p>{@code 0} uses the limit of its instance type.
     *
     * @return the optional memory ceiling, in MiB, of the single k3s node container
     */
    public int getMaxMemoryMib() {
        return maxMemoryMib;
    }

    /**
     * Returns the optional vCPU ceiling of the single k3s node container.
     *
     * <p>{@code 0} uses the limit of its instance type.
     *
     * @return the optional vCPU ceiling of the single k3s node container
     */
    public int getMaxVcpus() {
        return maxVcpus;
    }

    /**
     * Returns the image template for k3s images when a Kubernetes version is specified (e.g.
     * {@code custom-registry.internal/k3s:v%s}).
     *
     * <p>If unset, Floci maps supported Kubernetes versions to stable upstream k3s images.
     *
     * @return the image template for k3s images when a Kubernetes version is specified (e.g. {@code custom-registry.internal/k3s:v%s}), or {@link Optional#empty()} if not configured
     */
    public Optional<String> getImageTemplate() {
        return Optional.ofNullable(imageTemplate);
    }

    /**
     * Returns whether an IMDS link-local proxy ({@code 169.254.169.254:80}) relaying to Floci's EC2 metadata
     * service is exposed inside the cluster container's network namespace.
     *
     * @return whether an IMDS link-local proxy ({@code 169.254.169.254:80}) relaying to Floci's EC2 metadata service is exposed inside the cluster container's network namespace
     */
    public boolean isImds() {
        return imds;
    }

    /**
     * Returns whether link-local IMDS traffic from ordinary pod network namespaces is routed to the node's
     * link-local listener.
     *
     * <p>Requires the IMDS proxy to be enabled.
     *
     * @return whether link-local IMDS traffic from ordinary pod network namespaces is routed to the node's link-local listener
     */
    public boolean isImdsPodNetwork() {
        return imdsPodNetwork;
    }

    /**
     * Returns whether pods get addresses from IPv4 /28 prefixes of their node's subnet.
     *
     * @return {@code true} if pods get VPC addresses
     */
    public boolean isVpcPodNetwork() {
        return vpcPodNetwork;
    }

    /**
     * Returns how many /28 prefixes a node holds with the VPC pod network.
     *
     * @return the number of /28 prefixes per node
     */
    public int getVpcPodPrefixes() {
        return vpcPodPrefixes;
    }

    /**
     * Returns whether k3s is configured with the cluster's OIDC signing keypair and Floci's OIDC issuer URL,
     * enabling in-cluster IAM Roles for Service Accounts (IRSA).
     *
     * @return whether k3s is configured with the cluster's OIDC signing keypair and Floci's OIDC issuer URL, enabling in-cluster IAM Roles for Service Accounts (IRSA)
     */
    public boolean isIrsaSigningKey() {
        return irsaSigningKey;
    }

    /**
     * Returns whether a mutating admission webhook injecting EKS Pod Identity credentials is registered in
     * each new cluster.
     *
     * <p>Requires Floci's TLS to be enabled, because Kubernetes rejects an admission webhook URL that is not
     * {@code https}; with TLS off the webhook is skipped with a warning.
     *
     * @return whether a mutating admission webhook injecting EKS Pod Identity credentials is registered in each new cluster
     */
    public boolean isPodIdentityWebhook() {
        return podIdentityWebhook;
    }

    /**
     * Returns whether cluster containers use Floci's embedded DNS server, so that Route 53 private hosted
     * zone records resolve from inside cluster pods.
     *
     * @return whether cluster containers use Floci's embedded DNS server, so that Route 53 private hosted zone records resolve from inside cluster pods
     */
    public boolean isEmbeddedDns() {
        return embeddedDns;
    }

    /**
     * Returns whether static routes inside EKS cluster containers are programmed from the emulated VPC route
     * tables associated with the cluster's subnets or VPC.
     *
     * @return whether static routes inside EKS cluster containers are programmed from the emulated VPC route tables associated with the cluster's subnets or VPC
     */
    public boolean isVpcRouteProgramming() {
        return vpcRouteProgramming;
    }

    /**
     * Returns the EC2 catalog instance type the k3s node container is sized from, in place of its first node group's type.
     *
     * <p>The node group, the node's {@code node.kubernetes.io/instance-type} label and the synthesized EC2 instance keep the requested type. A type absent from the catalog is ignored with a warning; the maximum memory and vCPU limits still apply.
     *
     * @return the EC2 catalog instance type the k3s node container is sized from, in place of its first node group's type, or empty to keep Floci's default
     */
    public Optional<String> getNodeInstanceType() {
        return Optional.ofNullable(nodeInstanceType);
    }

    /**
     * Returns the hostname advertised for {@code endpoint-mode=host} cluster endpoints instead of {@code localhost}, for clients on other machines.
     *
     * <p>It is also added to the k3s server certificate as a SAN, so the endpoint still verifies against the cluster CA.
     *
     * @return the hostname advertised for {@code endpoint-mode=host} cluster endpoints instead of {@code localhost}, for clients on other machines, or empty to keep Floci's default
     */
    public Optional<String> getEndpointHost() {
        return Optional.ofNullable(endpointHost);
    }

    @Override
    public void applyEnvVarsToContainer(Container<?> container) {
        container.withEnv("FLOCI_SERVICES_EKS_ENABLED", String.valueOf(isEnabled()));

        if (isEnabled()) {
            container.withEnv("FLOCI_SERVICES_EKS_MOCK", String.valueOf(mock));
            container.withEnv("FLOCI_SERVICES_EKS_PROVIDER", provider);
            container.withEnv("FLOCI_SERVICES_EKS_DEFAULT_IMAGE", defaultImage);
            container.withEnv("FLOCI_SERVICES_EKS_API_SERVER_BASE_PORT", String.valueOf(apiServerBasePort));
            container.withEnv("FLOCI_SERVICES_EKS_API_SERVER_MAX_PORT", String.valueOf(getApiServerMaxPort()));
            container.withEnv("FLOCI_SERVICES_EKS_ENDPOINT_MODE", endpointMode);
            container.withEnv("FLOCI_SERVICES_EKS_IAM_AUTH_WEBHOOK", String.valueOf(iamAuthWebhook));
            container.withEnv("FLOCI_SERVICES_EKS_ECR_REGISTRY_MIRROR", String.valueOf(ecrRegistryMirror));
            container.withEnv("FLOCI_SERVICES_EKS_DISABLE_CNI", String.valueOf(disableCni));
            container.withEnv("FLOCI_SERVICES_EKS_DEFAULT_STORAGE_CLASS", String.valueOf(defaultStorageClass));
            container.withEnv("FLOCI_SERVICES_EKS_BLOCK_STORAGE_PROVISIONER_IMAGE", blockStorageProvisionerImage);
            container.withEnv("FLOCI_SERVICES_EKS_BLOCK_STORAGE_HELPER_IMAGE", blockStorageHelperImage);

            if (dockerNetwork != null) {
                container.withEnv("FLOCI_SERVICES_EKS_DOCKER_NETWORK", dockerNetwork);
            }

            container.withEnv("FLOCI_SERVICES_EKS_MAX_MEMORY_MIB", String.valueOf(maxMemoryMib));
            container.withEnv("FLOCI_SERVICES_EKS_MAX_VCPUS", String.valueOf(maxVcpus));

            if (imageTemplate != null) {
                container.withEnv("FLOCI_SERVICES_EKS_IMAGE_TEMPLATE", imageTemplate);
            }

            container.withEnv("FLOCI_SERVICES_EKS_IMDS", String.valueOf(imds));
            container.withEnv("FLOCI_SERVICES_EKS_IMDS_POD_NETWORK", String.valueOf(imdsPodNetwork));
            container.withEnv("FLOCI_SERVICES_EKS_VPC_POD_NETWORK", String.valueOf(vpcPodNetwork));
            container.withEnv("FLOCI_SERVICES_EKS_VPC_POD_PREFIXES", String.valueOf(vpcPodPrefixes));
            container.withEnv("FLOCI_SERVICES_EKS_IRSA_SIGNING_KEY", String.valueOf(irsaSigningKey));
            container.withEnv("FLOCI_SERVICES_EKS_POD_IDENTITY_WEBHOOK", String.valueOf(podIdentityWebhook));
            container.withEnv("FLOCI_SERVICES_EKS_EMBEDDED_DNS", String.valueOf(embeddedDns));
            container.withEnv("FLOCI_SERVICES_EKS_VPC_ROUTE_PROGRAMMING", String.valueOf(vpcRouteProgramming));

            if (nodeInstanceType != null) {
                container.withEnv("FLOCI_SERVICES_EKS_NODE_INSTANCE_TYPE", nodeInstanceType);
            }

            if (endpointHost != null) {
                container.withEnv("FLOCI_SERVICES_EKS_ENDPOINT_HOST", endpointHost);
            }
        }
    }

    @Override
    public void applyExposedPortsToContainer(Container<?> container) {
        if (isEnabled()) {
            for (int port = apiServerBasePort; port <= getApiServerMaxPort(); port++) {
                container.addExposedPorts(port);
            }
        }
    }

    @Override
    public boolean requiresDockerSocket() {
        return isEnabled() && !mock;
    }

    /**
     * Builder for {@link EksConfig}.
     */
    public static class Builder extends AbstractServiceConfigBuilder<Builder, EksConfig> {

        private boolean mock = DEFAULT_MOCK;
        private String provider = DEFAULT_PROVIDER;
        private String defaultImage = DEFAULT_IMAGE;
        private int apiServerBasePort = DEFAULT_API_SERVER_BASE_PORT;
        private int apiServerPortsCount = DEFAULT_API_SERVER_PORTS_COUNT;
        private String dockerNetwork;
        private String endpointMode = DEFAULT_ENDPOINT_MODE;
        private boolean iamAuthWebhook = DEFAULT_IAM_AUTH_WEBHOOK;
        private boolean ecrRegistryMirror = DEFAULT_ECR_REGISTRY_MIRROR;
        private boolean disableCni = DEFAULT_DISABLE_CNI;
        private boolean defaultStorageClass = DEFAULT_DEFAULT_STORAGE_CLASS;
        private String blockStorageProvisionerImage = DEFAULT_BLOCK_STORAGE_PROVISIONER_IMAGE;
        private String blockStorageHelperImage = DEFAULT_BLOCK_STORAGE_HELPER_IMAGE;
        private int maxMemoryMib = DEFAULT_MAX_MEMORY_MIB;
        private int maxVcpus = DEFAULT_MAX_VCPUS;
        private String imageTemplate;
        private boolean imds = DEFAULT_IMDS;
        private boolean imdsPodNetwork = DEFAULT_IMDS_POD_NETWORK;
        private boolean vpcPodNetwork = DEFAULT_VPC_POD_NETWORK;
        private int vpcPodPrefixes = DEFAULT_VPC_POD_PREFIXES;
        private boolean irsaSigningKey = DEFAULT_IRSA_SIGNING_KEY;
        private boolean podIdentityWebhook = DEFAULT_POD_IDENTITY_WEBHOOK;
        private boolean embeddedDns = DEFAULT_EMBEDDED_DNS;
        private boolean vpcRouteProgramming = DEFAULT_VPC_ROUTE_PROGRAMMING;
        private String nodeInstanceType;
        private String endpointHost;

        private Builder() {
            // Allow instantiation only via EksConfig.builder()
        }

        /**
         * Creates a new builder initialized with the values of the given {@link EksConfig}.
         *
         * @param instance the configuration instance to copy values from
         */
        private Builder(EksConfig instance) {
            super(instance);
            this.mock = instance.isMock();
            this.provider = instance.getProvider();
            this.defaultImage = instance.getDefaultImage();
            this.apiServerBasePort = instance.getApiServerBasePort();
            this.apiServerPortsCount = instance.getApiServerPortsCount();
            this.dockerNetwork = instance.getDockerNetwork();
            this.endpointMode = instance.getEndpointMode();
            this.iamAuthWebhook = instance.isIamAuthWebhook();
            this.ecrRegistryMirror = instance.isEcrRegistryMirror();
            this.disableCni = instance.isDisableCni();
            this.defaultStorageClass = instance.isDefaultStorageClass();
            this.blockStorageProvisionerImage = instance.getBlockStorageProvisionerImage();
            this.blockStorageHelperImage = instance.getBlockStorageHelperImage();
            this.maxMemoryMib = instance.getMaxMemoryMib();
            this.maxVcpus = instance.getMaxVcpus();
            this.imageTemplate = instance.getImageTemplate().orElse(null);
            this.imds = instance.isImds();
            this.imdsPodNetwork = instance.isImdsPodNetwork();
            this.vpcPodNetwork = instance.isVpcPodNetwork();
            this.vpcPodPrefixes = instance.getVpcPodPrefixes();
            this.irsaSigningKey = instance.isIrsaSigningKey();
            this.podIdentityWebhook = instance.isPodIdentityWebhook();
            this.embeddedDns = instance.isEmbeddedDns();
            this.vpcRouteProgramming = instance.isVpcRouteProgramming();
            this.nodeInstanceType = instance.getNodeInstanceType().orElse(null);
            this.endpointHost = instance.getEndpointHost().orElse(null);
        }

        /**
         * Sets whether clusters go straight to ACTIVE without starting real Docker containers.
         *
         * @param mock {@code true} to enable mock mode (default {@value DEFAULT_MOCK})
         * @return this builder
         */
        public Builder mock(boolean mock) {
            this.mock = mock;
            return this;
        }

        /**
         * Sets the Kubernetes provider used for EKS clusters.
         *
         * @param provider the provider name (default {@value DEFAULT_PROVIDER})
         * @return this builder
         */
        public Builder provider(String provider) {
            this.provider = provider;
            return this;
        }

        /**
         * Sets the default Docker image for EKS (k3s) instances.
         *
         * @param defaultImage the image name (default {@value DEFAULT_IMAGE})
         * @return this builder
         */
        public Builder defaultImage(String defaultImage) {
            this.defaultImage = defaultImage;
            return this;
        }

        /**
         * Sets the port range for the EKS API server.
         *
         * @param basePort the base port (default {@value DEFAULT_API_SERVER_BASE_PORT})
         * @param amount   the amount of ports (default {@value DEFAULT_API_SERVER_PORTS_COUNT})
         * @return this builder
         */
        public Builder apiServerPortRange(int basePort, int amount) {
            this.apiServerBasePort = basePort;
            this.apiServerPortsCount = amount;
            return this;
        }

        /**
         * Sets the Docker network that EKS containers should join.
         *
         * @param dockerNetwork the network name, or {@code null} to use the default bridge
         * @return this builder
         */
        public Builder dockerNetwork(String dockerNetwork) {
            this.dockerNetwork = dockerNetwork;
            return this;
        }

        /**
         * Sets the endpoint mode used in {@code describe-cluster} responses.
         *
         * <ul>
         *   <li>{@code host} (default) — {@code https://localhost:<hostPort>}</li>
         *   <li>{@code network} — the container DNS name {@code https://floci-eks-<name>:6443}</li>
         * </ul>
         *
         * @param endpointMode the endpoint mode (default {@value DEFAULT_ENDPOINT_MODE})
         * @return this builder
         */
        public Builder endpointMode(String endpointMode) {
            this.endpointMode = endpointMode;
            return this;
        }

        /**
         * Controls whether a token-authentication webhook is wired into k3s so that the bearer
         * token produced by {@code aws eks get-token} is validated by Floci and mapped to
         * cluster-admin.
         *
         * @param iamAuthWebhook {@code true} to enable the IAM auth webhook (default {@value DEFAULT_IAM_AUTH_WEBHOOK})
         * @return this builder
         */
        public Builder iamAuthWebhook(boolean iamAuthWebhook) {
            this.iamAuthWebhook = iamAuthWebhook;
            return this;
        }

        /**
         * Controls whether each new k3s cluster gets a generated
         * {@code /etc/rancher/k3s/registries.yaml} that mirrors every ECR repository URI the
         * emulator can mint, and the cluster's and default account's registry hosts as AWS names
         * them, to the registry container's in-network endpoint, so pods can pull images pushed to
         * Floci ECR without any manual containerd configuration. Only takes effect when ECR is also
         * enabled.
         *
         * @param ecrRegistryMirror {@code true} to enable the ECR registry mirror (default {@value DEFAULT_ECR_REGISTRY_MIRROR})
         * @return this builder
         */
        public Builder ecrRegistryMirror(boolean ecrRegistryMirror) {
            this.ecrRegistryMirror = ecrRegistryMirror;
            return this;
        }

        /**
         * Controls whether k3s starts with {@code --flannel-backend=none --disable-network-policy
         * --disable-kube-proxy} instead of its bundled networking stack.
         *
         * <p>k3s's default flannel CNI and kube-proxy run embedded in the k3s server process
         * itself (not separate, killable DaemonSets), so a real CNI (e.g. Cilium) can only cleanly
         * take over if k3s never starts its own in the first place — there is no way to evict them
         * after the fact. CoreDNS, local-path-provisioner, and metrics-server are unaffected; they
         * don't depend on which CNI is in place.
         *
         * @param disableCni {@code true} to disable k3s's bundled CNI, network policy, and
         *                   kube-proxy (default {@value DEFAULT_DISABLE_CNI})
         * @return this builder
         */
        public Builder disableCni(boolean disableCni) {
            this.disableCni = disableCni;
            return this;
        }

        /**
         * Controls whether clusters keep k3s's bundled local-path provisioner and default StorageClass.
         *
         * <p>When {@code false}, k3s starts with {@code --disable=local-storage}, so clusters match AWS EKS
         * by starting with no default StorageClass and no host-path provisioner. Set to {@code true} for
         * local workloads that rely on automatic volume binding without installing a CSI driver. Like
         * {@link #disableCni(boolean)}, this only takes effect at k3s startup.
         *
         * @param defaultStorageClass {@code true} to keep k3s's local-path provisioner and default
         *                            StorageClass (default {@value DEFAULT_DEFAULT_STORAGE_CLASS})
         * @return this builder
         */
        public Builder defaultStorageClass(boolean defaultStorageClass) {
            this.defaultStorageClass = defaultStorageClass;
            return this;
        }

        /**
         * Sets the local-path provisioner image that serves EKS Auto Mode block storage: while a cluster's
         * {@code storageConfig.blockStorage} is enabled, claims of a StorageClass whose provisioner is
         * {@code ebs.csi.eks.amazonaws.com} are provisioned from the node's disk by it. The default is the version
         * k3s v1.36.0+k3s1 bundles.
         *
         * @param blockStorageProvisionerImage the block storage provisioner image (default {@value DEFAULT_BLOCK_STORAGE_PROVISIONER_IMAGE})
         * @return this builder
         */
        public Builder blockStorageProvisionerImage(String blockStorageProvisionerImage) {
            this.blockStorageProvisionerImage = blockStorageProvisionerImage;
            return this;
        }

        /**
         * Sets the image of the helper pods that the block storage provisioner runs to create and remove volumes.
         *
         * @param blockStorageHelperImage the block storage helper image (default {@value DEFAULT_BLOCK_STORAGE_HELPER_IMAGE})
         * @return this builder
         */
        public Builder blockStorageHelperImage(String blockStorageHelperImage) {
            this.blockStorageHelperImage = blockStorageHelperImage;
            return this;
        }

        /**
         * Sets the optional memory ceiling, in MiB, of the single k3s node container.
         *
         * <p>{@code 0} uses the limit of its instance type.
         *
         * @param maxMemoryMib the optional memory ceiling, in MiB, of the single k3s node container (default {@value DEFAULT_MAX_MEMORY_MIB})
         * @return this builder
         */
        public Builder maxMemoryMib(int maxMemoryMib) {
            this.maxMemoryMib = maxMemoryMib;
            return this;
        }

        /**
         * Sets the optional vCPU ceiling of the single k3s node container.
         *
         * <p>{@code 0} uses the limit of its instance type.
         *
         * @param maxVcpus the optional vCPU ceiling of the single k3s node container (default {@value DEFAULT_MAX_VCPUS})
         * @return this builder
         */
        public Builder maxVcpus(int maxVcpus) {
            this.maxVcpus = maxVcpus;
            return this;
        }

        /**
         * Sets the image template for k3s images when a Kubernetes version is specified (e.g.
         * {@code custom-registry.internal/k3s:v%s}).
         *
         * <p>If unset, Floci maps supported Kubernetes versions to stable upstream k3s images.
         *
         * @param imageTemplate the image template for k3s images when a Kubernetes version is specified (e.g. {@code custom-registry.internal/k3s:v%s}), or {@code null} to use Floci's default
         * @return this builder
         */
        public Builder imageTemplate(String imageTemplate) {
            this.imageTemplate = imageTemplate;
            return this;
        }

        /**
         * Sets whether an IMDS link-local proxy ({@code 169.254.169.254:80}) relaying to Floci's EC2 metadata
         * service is exposed inside the cluster container's network namespace.
         *
         * @param imds whether an IMDS link-local proxy ({@code 169.254.169.254:80}) relaying to Floci's EC2 metadata service is exposed inside the cluster container's network namespace (default {@value DEFAULT_IMDS})
         * @return this builder
         */
        public Builder imds(boolean imds) {
            this.imds = imds;
            return this;
        }

        /**
         * Sets whether link-local IMDS traffic from ordinary pod network namespaces is routed to the node's
         * link-local listener.
         *
         * <p>Requires the IMDS proxy to be enabled.
         *
         * @param imdsPodNetwork whether link-local IMDS traffic from ordinary pod network namespaces is routed to the node's link-local listener (default {@value DEFAULT_IMDS_POD_NETWORK})
         * @return this builder
         */
        public Builder imdsPodNetwork(boolean imdsPodNetwork) {
            this.imdsPodNetwork = imdsPodNetwork;
            return this;
        }

        /**
         * Sets whether pods get addresses from IPv4 /28 prefixes of their node's subnet, which the node holds on its
         * network interface, as the Amazon VPC CNI plugin's prefix delegation assigns them, instead of k3s's own pod
         * network. A node needs an address in a Docker-backed subnet for it.
         *
         * @param vpcPodNetwork {@code true} to give pods VPC addresses (default {@value DEFAULT_VPC_POD_NETWORK})
         * @return this builder
         */
        public Builder vpcPodNetwork(boolean vpcPodNetwork) {
            this.vpcPodNetwork = vpcPodNetwork;
            return this;
        }

        /**
         * Sets how many /28 prefixes a node holds with {@link #vpcPodNetwork(boolean)}: two by default, as a node
         * running pods holds under the VPC CNI's default {@code WARM_PREFIX_TARGET} of one. With the VPC pod network
         * on, Floci refuses to start unless it is between 1 and 16.
         *
         * @param vpcPodPrefixes the number of /28 prefixes per node (default {@value DEFAULT_VPC_POD_PREFIXES})
         * @return this builder
         */
        public Builder vpcPodPrefixes(int vpcPodPrefixes) {
            this.vpcPodPrefixes = vpcPodPrefixes;
            return this;
        }

        /**
         * Sets whether k3s is configured with the cluster's OIDC signing keypair and Floci's OIDC issuer URL,
         * enabling in-cluster IAM Roles for Service Accounts (IRSA).
         *
         * @param irsaSigningKey whether k3s is configured with the cluster's OIDC signing keypair and Floci's OIDC issuer URL, enabling in-cluster IAM Roles for Service Accounts (IRSA) (default {@value DEFAULT_IRSA_SIGNING_KEY})
         * @return this builder
         */
        public Builder irsaSigningKey(boolean irsaSigningKey) {
            this.irsaSigningKey = irsaSigningKey;
            return this;
        }

        /**
         * Sets whether a mutating admission webhook injecting EKS Pod Identity credentials is registered in
         * each new cluster.
         *
         * <p>Requires Floci's TLS to be enabled, because Kubernetes rejects an admission webhook URL that is
         * not {@code https}; with TLS off the webhook is skipped with a warning.
         *
         * @param podIdentityWebhook whether a mutating admission webhook injecting EKS Pod Identity credentials is registered in each new cluster (default {@value DEFAULT_POD_IDENTITY_WEBHOOK})
         * @return this builder
         */
        public Builder podIdentityWebhook(boolean podIdentityWebhook) {
            this.podIdentityWebhook = podIdentityWebhook;
            return this;
        }

        /**
         * Sets whether cluster containers use Floci's embedded DNS server, so that Route 53 private hosted
         * zone records resolve from inside cluster pods.
         *
         * @param embeddedDns whether cluster containers use Floci's embedded DNS server, so that Route 53 private hosted zone records resolve from inside cluster pods (default {@value DEFAULT_EMBEDDED_DNS})
         * @return this builder
         */
        public Builder embeddedDns(boolean embeddedDns) {
            this.embeddedDns = embeddedDns;
            return this;
        }

        /**
         * Sets whether static routes inside EKS cluster containers are programmed from the emulated VPC route
         * tables associated with the cluster's subnets or VPC.
         *
         * @param vpcRouteProgramming whether static routes inside EKS cluster containers are programmed from the emulated VPC route tables associated with the cluster's subnets or VPC (default {@value DEFAULT_VPC_ROUTE_PROGRAMMING})
         * @return this builder
         */
        public Builder vpcRouteProgramming(boolean vpcRouteProgramming) {
            this.vpcRouteProgramming = vpcRouteProgramming;
            return this;
        }

        /**
         * Sets the EC2 catalog instance type the k3s node container is sized from, in place of its first node group's type.
         *
         * <p>The node group, the node's {@code node.kubernetes.io/instance-type} label and the synthesized EC2 instance keep the requested type. A type absent from the catalog is ignored with a warning; the maximum memory and vCPU limits still apply.
         *
         * @param nodeInstanceType the EC2 catalog instance type the k3s node container is sized from, in place of its first node group's type, or {@code null} to keep Floci's default
         * @return this builder
         */
        public Builder nodeInstanceType(String nodeInstanceType) {
            this.nodeInstanceType = nodeInstanceType;
            return this;
        }

        /**
         * Sets the hostname advertised for {@code endpoint-mode=host} cluster endpoints instead of {@code localhost}, for clients on other machines.
         *
         * <p>It is also added to the k3s server certificate as a SAN, so the endpoint still verifies against the cluster CA.
         *
         * @param endpointHost the hostname advertised for {@code endpoint-mode=host} cluster endpoints instead of {@code localhost}, for clients on other machines, or {@code null} to keep Floci's default
         * @return this builder
         */
        public Builder endpointHost(String endpointHost) {
            this.endpointHost = endpointHost;
            return this;
        }

        /**
         * Creates an immutable {@link EksConfig} from this builder.
         *
         * @return the EKS configuration
         */
        @Override
        public EksConfig build() {
            return new EksConfig(this);
        }
    }
}
