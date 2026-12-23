# Changelog

## [2.19.0](https://github.com/floci-io/testcontainers-floci/compare/v2.18.1...v2.19.0) (2026-12-23)


### Features

* add support for Floci AWS 2.6.0 ([#600](https://github.com/floci-io/testcontainers-floci/issues/600)) ([4b8483a](https://github.com/floci-io/testcontainers-floci/commit/4b8483a0874e3808fe6ddf4286d918126fe8c1f7))
* add support for Floci AZ 0.18.0 ([#599](https://github.com/floci-io/testcontainers-floci/issues/599)) ([613210a](https://github.com/floci-io/testcontainers-floci/commit/613210a443edfb4b8f965b0f7a906262c17b1f60))
* add support for Floci GCP 0.14.0 ([#598](https://github.com/floci-io/testcontainers-floci/issues/598)) ([4e35b08](https://github.com/floci-io/testcontainers-floci/commit/4e35b08aab73108b04d86ed0b091101f55aa9660))
* add support for Floci OCI 0.8.0 ([#597](https://github.com/floci-io/testcontainers-floci/issues/597)) ([abc6dcc](https://github.com/floci-io/testcontainers-floci/commit/abc6dccbbec01b5530d1c01bf3d6951395dc39c3))
* **az:** add strict parity override setters ([#626](https://github.com/floci-io/testcontainers-floci/issues/626)) ([4c95f13](https://github.com/floci-io/testcontainers-floci/commit/4c95f136f491f430b7813dd8cd489619a2d94248))
* pass the mapped endpoint to Floci as its base URL ([#602](https://github.com/floci-io/testcontainers-floci/issues/602)) ([eb24557](https://github.com/floci-io/testcontainers-floci/commit/eb24557d0303d425a4b89776468b376f2a5bef69))


### Bug Fixes

* **az:** drop a parity override's variable when the override is cleared ([#627](https://github.com/floci-io/testcontainers-floci/issues/627)) ([4d7242a](https://github.com/floci-io/testcontainers-floci/commit/4d7242a4972303ab5a8b1fff5ea2018c0030eb67))
* **config:** preserve canonical settings and legacy overrides ([#634](https://github.com/floci-io/testcontainers-floci/issues/634)) ([0f3762b](https://github.com/floci-io/testcontainers-floci/commit/0f3762b5a9a50d63a68804c0e6d1a5c9a12a1d27))
* disable SELinux label separation while the Docker socket is mounted ([#601](https://github.com/floci-io/testcontainers-floci/issues/601)) ([934adae](https://github.com/floci-io/testcontainers-floci/commit/934adae7e18b388000bb496f032ea0c356750fe9)), refs [#543](https://github.com/floci-io/testcontainers-floci/issues/543)


### Dependencies

* The following workspace dependencies were updated
    * io.floci:testcontainers-floci-bom bumped to 2.19.0

## [2.18.1](https://github.com/floci-io/testcontainers-floci/compare/v2.18.0...v2.18.1) (2026-12-19)


### Bug Fixes

* align modules with current stable emulator releases ([11fee5e](https://github.com/floci-io/testcontainers-floci/commit/11fee5e8ab4e3a0932cbe9f65281fbcf0bd469e4))
* **ci:** handle read-only PR metadata publishing ([#633](https://github.com/floci-io/testcontainers-floci/issues/633)) ([1c9d410](https://github.com/floci-io/testcontainers-floci/commit/1c9d410c8389509c3e1e23bc87991612209f238f))
* **core:** wait for initialization hooks during startup ([#632](https://github.com/floci-io/testcontainers-floci/issues/632)) ([7d0d92b](https://github.com/floci-io/testcontainers-floci/commit/7d0d92bbb4100b845ebfdbb3241c3cc8c5eb50a1))


### Dependencies

* The following workspace dependencies were updated
    * io.floci:testcontainers-floci-bom bumped to 2.18.1

## [2.18.0](https://github.com/floci-io/testcontainers-floci/compare/v2.17.0...v2.18.0) (2026-12-07)


### Features

* add Aurora DSQL service support ([5af5217](https://github.com/floci-io/testcontainers-floci/commit/5af521789abc0652586f504860b11be4fa2df7cc))
* add EC2 Instance Connect service support ([9e584e2](https://github.com/floci-io/testcontainers-floci/commit/9e584e2c1732ff4889cab26d606ee41cc5e37534))
* add EventBridge V2 service support ([cf561f3](https://github.com/floci-io/testcontainers-floci/commit/cf561f3a28bf5002c98f61219ee1bbbf2a966f7e))
* add Payment Cryptography service support ([01fd904](https://github.com/floci-io/testcontainers-floci/commit/01fd904fb158cacbf78e9e12b756f57be6c9291d))
* add QuickSight service support ([aa94c20](https://github.com/floci-io/testcontainers-floci/commit/aa94c2097f6b1d65e1fe42782cb5fa12b34fa93a))
* add Resource Groups service support ([576a7c1](https://github.com/floci-io/testcontainers-floci/commit/576a7c1fa1d3b761b9abc9f3d6fbe6256f26d0aa))
* add Signer service support ([7b0c0d9](https://github.com/floci-io/testcontainers-floci/commit/7b0c0d91d33a118b2154544c7c0b597de5ea60be))
* add X-Ray service support ([351a93c](https://github.com/floci-io/testcontainers-floci/commit/351a93cfa45329d2f232080f8715c3ff1329dce3))
* **applicationautoscaling:** add scheduledActionIntervalSeconds config property ([7a69633](https://github.com/floci-io/testcontainers-floci/commit/7a69633a2e81fc012fc05c4421c4ae55b567fc64))
* **az:** add ARM template deployments service support ([999b94b](https://github.com/floci-io/testcontainers-floci/commit/999b94b6b9a74fea4d2eb774886bd5722679bbdb))
* **az:** add Azure Management Groups service support ([eacab5d](https://github.com/floci-io/testcontainers-floci/commit/eacab5d0ab2a58da12f7079cd6939fea294f43b2))
* **az:** add Azure Resource Graph service support ([0aac9bf](https://github.com/floci-io/testcontainers-floci/commit/0aac9bf5a693ee34540ac170f2a143b034991169))
* **az:** add Azure role-based access control service support ([598515e](https://github.com/floci-io/testcontainers-floci/commit/598515e43d40d4891bc5be4a6dad8268eb252bc8))
* **az:** add entra validateUserCredentials and seedFile config properties ([d6161be](https://github.com/floci-io/testcontainers-floci/commit/d6161bee6cc1e636f96db49df294fc403f0d915c))
* **az:** add monitor activityLogEnabled, activityLogCapacity and activityLogPageSize config properties ([656dc8d](https://github.com/floci-io/testcontainers-floci/commit/656dc8dc34d62657a3b09bf50c6f4061f9e72498))
* **az:** add per-cloud defaultLocation to directory config ([913e680](https://github.com/floci-io/testcontainers-floci/commit/913e680ba86e56569d483ca3d3116886cfeae590))
* **az:** add policy enforcement and insights config properties ([c9683a2](https://github.com/floci-io/testcontainers-floci/commit/c9683a2db7f3aa6c1bfa4cbbe29af5d5fa661316))
* **az:** add strictTokens, strictProviders, strictNames, locationNormalize, strictLocations and tenantScoping parity overrides ([bde3b64](https://github.com/floci-io/testcontainers-floci/commit/bde3b64042a90274bc59086aee89ae8a3b588ae1))
* **az:** add tls caCertPath, caKeyPath and publicHosts config properties ([9ea319b](https://github.com/floci-io/testcontainers-floci/commit/9ea319b3ffc8973886499a223eaa33bbd2800b8b))
* **az:** make event grid defaultRegion optional ([5c4f753](https://github.com/floci-io/testcontainers-floci/commit/5c4f75390c1f03495b345cbc847ef33098efe5f1))
* **bedrock-runtime:** add proxyErrorBodyTimeoutMillis config property ([e010f82](https://github.com/floci-io/testcontainers-floci/commit/e010f82e8dc8b015cae53793515aaf0a086a9414))
* **codeartifact:** add cargoImage config property ([37ce9fd](https://github.com/floci-io/testcontainers-floci/commit/37ce9fdd100d406a4a31f66e12218b3b82457c3c))
* **codepipeline:** add workerPollIntervalMs config property ([f4726bd](https://github.com/floci-io/testcontainers-floci/commit/f4726bd7a459165c4ca72f08027e8bbca53854fa))
* **cognito:** add googleIssuer config property ([e7903b6](https://github.com/floci-io/testcontainers-floci/commit/e7903b67d43a6b2dda4aae240f99b1bc3bd9cbd6))
* **core:** call the /_floci control plane on every cloud, with a fallback for older images ([#577](https://github.com/floci-io/testcontainers-floci/issues/577)) ([9eab095](https://github.com/floci-io/testcontainers-floci/commit/9eab0958df26af93fa99fcde7f0304cb24c3c1c2))
* **dynamodb:** add latestRestorableLagSeconds config property ([6e8c9c4](https://github.com/floci-io/testcontainers-floci/commit/6e8c9c425d9a950dfbe3d467da9af5633f93a978))
* **ec2:** add managedPrefixListCatalogPath, enforceVcpuQuotas, publicIpFromServiceNetwork, mockPublicAddresses and mockPublicAddress config properties ([819d32a](https://github.com/floci-io/testcontainers-floci/commit/819d32a9fb420b3c9da14df5819ff6847bcd36fe))
* **ecs:** add dynamicAwsvpcHostPorts, hostPortBindAddress and allowPrivilegedContainers config properties ([98ef40a](https://github.com/floci-io/testcontainers-floci/commit/98ef40a168af2eabc710f562da85f9866512e93c))
* **eks:** add nodeInstanceType and endpointHost config properties ([5c81392](https://github.com/floci-io/testcontainers-floci/commit/5c813926fe9c2b1e7a903a4f0a77b03615f9ba32))
* **elbv2:** add backendKeepAlive and backendKeepAliveTimeoutSeconds config properties ([7b9d26e](https://github.com/floci-io/testcontainers-floci/commit/7b9d26e7196cb7cfabd50b32343bfc7df10d02af))
* **emr:** add step lifecycle, docker runner mode and YARN config properties ([fc7aeda](https://github.com/floci-io/testcontainers-floci/commit/fc7aeda550ce14917620ae12ad7f9fc28318a73b))
* **emrserverless:** add job run duration, docker runner mode and executor config properties ([be9698b](https://github.com/floci-io/testcontainers-floci/commit/be9698b31d116502c2d41714a9ecff7731f2d76f))
* **gcp:** add Cloud Billing service support ([8ce8757](https://github.com/floci-io/testcontainers-floci/commit/8ce87576f61c665525e9378dd7eba94094a7bcff))
* **gcp:** add Compute imageCatalog config property ([7f38626](https://github.com/floci-io/testcontainers-floci/commit/7f38626682dcf81828ff43b68fd44f6588b93405))
* **gcp:** add Compute instance container config properties ([a7904a8](https://github.com/floci-io/testcontainers-floci/commit/a7904a861c71ee6c2486aa414ca039f6d3fd1578))
* **gcp:** add GCS softDeleteSweepIntervalSeconds config property ([85d64cf](https://github.com/floci-io/testcontainers-floci/commit/85d64cf5847e2534ce2f37f71ed59e069d7bf845))
* **gcp:** add projects strict config ([7f39303](https://github.com/floci-io/testcontainers-floci/commit/7f3930393d6c48c94efda11a37f4dcf4236a34b3))
* **kinesis:** add creatingDelayMillis and updatingDelayMillis config properties ([1fe7135](https://github.com/floci-io/testcontainers-floci/commit/1fe7135cf389c9729bb0788d3daf31f8583e19a8))
* **lambda:** add reconcileContainersOnStartup, initTimeoutSeconds, containerDrainTimeoutSeconds and reactiveS3Sync config properties ([377b4fa](https://github.com/floci-io/testcontainers-floci/commit/377b4fa66fbe65915274eddeea3dda71f1b9b7eb))
* **msk:** add scramReconciliationIntervalMs config property ([6e65bdb](https://github.com/floci-io/testcontainers-floci/commit/6e65bdb79d17c26d97760aeaedd8d631616c1191))
* **mwaa:** update supportedVersions default to every Airflow 2.x version MWAA offers ([ebb38c9](https://github.com/floci-io/testcontainers-floci/commit/ebb38c9953a6c52702eb36514bb2a386d06d0ae5))
* **oci:** add Database with PostgreSQL service support ([e532855](https://github.com/floci-io/testcontainers-floci/commit/e5328557886da753f148618801e80fdc38b644e5))
* **oci:** add Governance Rules service support ([3f9c98e](https://github.com/floci-io/testcontainers-floci/commit/3f9c98e4c2987a67685fec29edb4abcb420cf9fb))
* **oci:** add OKE endpointMode config property ([5422efa](https://github.com/floci-io/testcontainers-floci/commit/5422efac8118b185be86c9c40bd99a19fdf2d9b8))
* **oci:** add Organizations service support ([2966260](https://github.com/floci-io/testcontainers-floci/commit/29662608f1d985f4f1dc9fec41257c758afdf23f))
* **oci:** remove Identity strictCompartments config property ([58d3390](https://github.com/floci-io/testcontainers-floci/commit/58d33908f019cd18904e027bcee8a5ae471c6f07))
* **rds:** add exportStagingBucket config property ([c95ef6f](https://github.com/floci-io/testcontainers-floci/commit/c95ef6fcdb78d2e98b6460d63de45ea69a7b4d64))
* **redshift-serverless:** add snapshot expiration, snapshot copy and scheduled action config properties ([f3ddf51](https://github.com/floci-io/testcontainers-floci/commit/f3ddf51767d9738680e5066f8b2f328de2503a3e))
* **redshift:** add snapshot, metrics and scheduled action config properties and update proxyMaxConnections default to 2000 ([099925f](https://github.com/floci-io/testcontainers-floci/commit/099925f40ee3cdf0dec069416c0b5d283adb8f33))
* **route53:** leave default nameservers unset unless configured ([4ecd982](https://github.com/floci-io/testcontainers-floci/commit/4ecd982b1deab5616587d11ff8431d775c5d421a))
* **route53:** return default nameservers as Optional ([405461d](https://github.com/floci-io/testcontainers-floci/commit/405461daeb38234ad267ced3efe1c86517b52450))
* **s3:** add restoreCompletionDelaySeconds config property ([86c03bc](https://github.com/floci-io/testcontainers-floci/commit/86c03bcdff8357df54f9f7fefd4bddf83f6dd3a2))
* **servicequotas:** add standardOnDemandVcpus config property ([21cb2c4](https://github.com/floci-io/testcontainers-floci/commit/21cb2c4f795f5447e608c8ab948b72853c7a41c0))
* **sqs:** add cloudwatchMetricsEnabled and endpointStrategy config properties ([32e57ab](https://github.com/floci-io/testcontainers-floci/commit/32e57abe5047f00f96f2dec9a6e2f34a9b6b3c94))
* **tls:** add extraCaPath config property ([a02d4f5](https://github.com/floci-io/testcontainers-floci/commit/a02d4f5eccc9de03193976b679699f8358e04b01))


### Bug Fixes

* added missing import after wrong rebase resolution ([02e7a9b](https://github.com/floci-io/testcontainers-floci/commit/02e7a9bfc2b6a8e0cb19c5bc2f0f7dee050af9b8))
* **az:** fixed compilation error after rebase resolution ([3438106](https://github.com/floci-io/testcontainers-floci/commit/3438106dd4205134cc4bd69c624ed66c11b17aff))
* **mwaa:** only set supported versions when explicitly configured ([aa0f95e](https://github.com/floci-io/testcontainers-floci/commit/aa0f95e5155bdf78470c01d3aad6cd02a8f039ce)), closes [#538](https://github.com/floci-io/testcontainers-floci/issues/538)


### Documentation

* **gcp:** list Compute instance containers as Docker-backed in the README ([9c9aaee](https://github.com/floci-io/testcontainers-floci/commit/9c9aaee9a4986de45cd6f98a9ec204ae710ecc41))
* point Slack links at floci.io/slack ([#554](https://github.com/floci-io/testcontainers-floci/issues/554)) ([6ee4736](https://github.com/floci-io/testcontainers-floci/commit/6ee47366e4227bf537c44c4f3dd07c1df7f3565a))
* point the AWS migration process at Floci's io.floci.aws package ([fb9da1a](https://github.com/floci-io/testcontainers-floci/commit/fb9da1ac5f758d662c77d509375a05fe91d9dfb5))
* **protocols:** describe how unclaimed requests are handled without strict claiming ([916bcbf](https://github.com/floci-io/testcontainers-floci/commit/916bcbf595995467995a6c1aa997f1cd143fa316))


### Dependencies

* The following workspace dependencies were updated
    * io.floci:testcontainers-floci-bom bumped to 2.18.0

## [2.17.0](https://github.com/floci-io/testcontainers-floci/compare/v2.16.1...v2.17.0) (2026-10-18)


### Features

* add Account Management service support ([d53d344](https://github.com/floci-io/testcontainers-floci/commit/d53d344f16718046cf9eed42b795d71bfe58649a))
* add AppIntegrations service support ([2e87c5d](https://github.com/floci-io/testcontainers-floci/commit/2e87c5df056b4d0f59ddf837d025b10a79ad2a12))
* add AWS Marketplace service support ([8f50c50](https://github.com/floci-io/testcontainers-floci/commit/8f50c501a04e5e81c962884a3bfc02234c3c7253))
* add BCM Pricing Calculator service support ([e242ea5](https://github.com/floci-io/testcontainers-floci/commit/e242ea57f2817d0f245d79023686868ec98549db))
* add Bedrock service support ([113c3df](https://github.com/floci-io/testcontainers-floci/commit/113c3dfa9d4b1d3340e35a491f52918a22ded1f1))
* add Budgets service support ([0762ee9](https://github.com/floci-io/testcontainers-floci/commit/0762ee99fb175082d41dd17b9e7ca8beed2f191c))
* add Classic ELB service support ([b42c886](https://github.com/floci-io/testcontainers-floci/commit/b42c8866a384ab1a8bceab0cb298768a555551d6))
* add CodeArtifact service support ([f92bdbe](https://github.com/floci-io/testcontainers-floci/commit/f92bdbeb62d6c344d88b7139040f4626df021f76))
* add Cognito Identity service support ([ec6c2e1](https://github.com/floci-io/testcontainers-floci/commit/ec6c2e183a555a53ddf777216f9d5a5c4d9e9935))
* add Control Catalog service support ([ab96e92](https://github.com/floci-io/testcontainers-floci/commit/ab96e927f1237e7bd9cf1ebff58952649e4cbe98))
* add DataSync service support ([f1b0275](https://github.com/floci-io/testcontainers-floci/commit/f1b02750322e4bd5af073e03d57480c1b7c27210))
* add Detective service support ([8934a0d](https://github.com/floci-io/testcontainers-floci/commit/8934a0dc728fba78843d69ac5c2e64c43d83ac95))
* add DLM (Data Lifecycle Manager) service support ([39cdd74](https://github.com/floci-io/testcontainers-floci/commit/39cdd74fdc222bd687d2247c1521fee2e827ff8b))
* add DMS (Database Migration Service) service support ([69eae2b](https://github.com/floci-io/testcontainers-floci/commit/69eae2b70855e83f9b3e50a91a35bd4fa9dc779a))
* add getServiceConfigs() to the Floci containers ([e69c4f3](https://github.com/floci-io/testcontainers-floci/commit/e69c4f388210b9957a804bfdc8d0447b652e99d1))
* add Global Accelerator service support ([29153a1](https://github.com/floci-io/testcontainers-floci/commit/29153a1ca3d6f0a52d1601cdb147c148ef4f8695))
* add IAM Access Analyzer service support ([34b7b9a](https://github.com/floci-io/testcontainers-floci/commit/34b7b9a5c610b86f97bb4087f065792d756f1471))
* add Identity Store service support ([7d91a34](https://github.com/floci-io/testcontainers-floci/commit/7d91a346dd6a03891747d92b27f4c00044fe90c4))
* add Inspector service support ([53e5d73](https://github.com/floci-io/testcontainers-floci/commit/53e5d736804c85f7522ca8712e96934186f0a928))
* add Macie service support ([965ac61](https://github.com/floci-io/testcontainers-floci/commit/965ac613749f3912ad5683f2a5c151e6eba7c14f))
* add NetworkConfig with security-group enforcement settings ([3b96e4f](https://github.com/floci-io/testcontainers-floci/commit/3b96e4f89001f7b743368778c73caef40201a80b))
* add OAM service support ([45462cb](https://github.com/floci-io/testcontainers-floci/commit/45462cbc5715ae4a727576b3ce22d29494f2fe8b))
* add PartitionsConfig for AWS partition settings ([7dfb573](https://github.com/floci-io/testcontainers-floci/commit/7dfb573f6524cd40222d74a3e2267be5f3368aa6))
* add Redshift Data API service support ([a639c58](https://github.com/floci-io/testcontainers-floci/commit/a639c588238a80971e96afbca452adfac84ea00e))
* add Redshift Serverless service support ([324eebd](https://github.com/floci-io/testcontainers-floci/commit/324eebd9f019231a1af33febe9c80b217f398651))
* add SageMaker service support ([333ccf3](https://github.com/floci-io/testcontainers-floci/commit/333ccf365f98a0ab4bbe34892c1bf8f39e09b429))
* add Security Hub service support ([4d5f30d](https://github.com/floci-io/testcontainers-floci/commit/4d5f30dd4195c0882d4e0e82f0d68b1372c635fc))
* add SSO OIDC service support ([f0cce55](https://github.com/floci-io/testcontainers-floci/commit/f0cce556a86397ae7858a8d0a617d4c2b92317c5))
* add Timestream for InfluxDB service support ([8fc42ab](https://github.com/floci-io/testcontainers-floci/commit/8fc42abfb8a44ae3bf1080663634940119d53303))
* add Translate service support ([8210e6d](https://github.com/floci-io/testcontainers-floci/commit/8210e6d1b1395750a75bedcb849e4d91e94342f2))
* add Verified Permissions service support ([7633a08](https://github.com/floci-io/testcontainers-floci/commit/7633a083f079fc2e5e95d3ec69c49255834bbe27))
* **amazonmq:** add amqpHostPortRange and consoleHostPortRange config properties ([2aa5005](https://github.com/floci-io/testcontainers-floci/commit/2aa5005ad04aff4e5b160249f8bea64747f456a2))
* **amazonmq:** update amqp and console host ports count default to 10 ([71629ec](https://github.com/floci-io/testcontainers-floci/commit/71629ec8cc26456f6ae81b73869abd827a851385))
* **apigateway:** add VTL execution limit config properties ([55187ab](https://github.com/floci-io/testcontainers-floci/commit/55187abed24aeb7865f8e697ca9f2ea25cfa4e97))
* **appsync:** add VTL limit, GraphQL sidecar and APPSYNC_JS runtime config properties ([c27d2c1](https://github.com/floci-io/testcontainers-floci/commit/c27d2c16d04472f57b99bcd0d451dc504beaf89e))
* **aws:** build FlociContainer on the shared core ([51b6a78](https://github.com/floci-io/testcontainers-floci/commit/51b6a781a2242a77468cba9d4948ffd63f286db8))
* **az:** add AKS service support ([f37734d](https://github.com/floci-io/testcontainers-floci/commit/f37734dad6717c9d1716dcead30cb08ce724c657))
* **az:** add API Management and Virtual Network service support ([178c050](https://github.com/floci-io/testcontainers-floci/commit/178c050718118ff999e956e31eecdf35819c9608))
* **az:** add ARM service support ([e20cad3](https://github.com/floci-io/testcontainers-floci/commit/e20cad392fce5898667df18f055325caa660b1e9))
* **az:** add AuthConfig ([12c7a53](https://github.com/floci-io/testcontainers-floci/commit/12c7a53e4353ee076de61a7c73fc461baf75fc35))
* **az:** add Azure Cache for Redis service support ([b77a31f](https://github.com/floci-io/testcontainers-floci/commit/b77a31fe2dd59dd598940dcc6f3e98501fa62754))
* **az:** add Azure Database for MariaDB service support ([c808f5a](https://github.com/floci-io/testcontainers-floci/commit/c808f5a212e9cd66a5a95fcabc66d2695e509871))
* **az:** add Azure Database for MySQL service support ([e64c132](https://github.com/floci-io/testcontainers-floci/commit/e64c1325aa3f92a3d6215d269e785cf8ad24fdeb))
* **az:** add Azure Database for PostgreSQL service support ([219ebb1](https://github.com/floci-io/testcontainers-floci/commit/219ebb127083d69494204f99ba3df4e82810d765))
* **az:** add Azure Functions service support ([abdaf21](https://github.com/floci-io/testcontainers-floci/commit/abdaf21cd3df3bad944ebb4c8304b3ea99d958f7))
* **az:** add Azure Policy service support ([b290b86](https://github.com/floci-io/testcontainers-floci/commit/b290b8683ca6ba3e16e22a4de65eaf6de3f641fb))
* **az:** add Azure SQL Database service support ([2e58714](https://github.com/floci-io/testcontainers-floci/commit/2e58714480ee7a5f6121849835ee26c3c25f047f))
* **az:** add Blob Storage service support ([af500ca](https://github.com/floci-io/testcontainers-floci/commit/af500cad0e54e9bfa2eb73299614bc5047b146f3))
* **az:** add Container Apps service support ([02e0198](https://github.com/floci-io/testcontainers-floci/commit/02e019836c548d2992023a6e3bdfaeeb0f9bed2a))
* **az:** add Container Instances service support ([e4897ea](https://github.com/floci-io/testcontainers-floci/commit/e4897eaf50c2b5fffa0a17299064be82778f4eef))
* **az:** add Container Registry service support ([e689e25](https://github.com/floci-io/testcontainers-floci/commit/e689e257972b35df1d86ac4957fc8530abcea2f5))
* **az:** add Cosmos DB service support ([649404f](https://github.com/floci-io/testcontainers-floci/commit/649404fe9de37e83058bde3e7a7b85d59254472a))
* **az:** add directory config for default cloud, tenants and subscriptions ([dd19790](https://github.com/floci-io/testcontainers-floci/commit/dd1979045b49c1ebbcc15bb6618adf67a28ab32b))
* **az:** add entra validateClientCredentials config property ([af3ae66](https://github.com/floci-io/testcontainers-floci/commit/af3ae665517ae2bb96fc5d16258eef4ada7f9347))
* **az:** add Event Grid service support ([87eec55](https://github.com/floci-io/testcontainers-floci/commit/87eec55dd6360ed416406fd17756498e991fa551))
* **az:** add Event Hubs service support ([f619826](https://github.com/floci-io/testcontainers-floci/commit/f6198265b401d29bec6b887ee9c60f89fc59a0bf))
* **az:** add Key Vault, Monitor and Graph service support ([7e44195](https://github.com/floci-io/testcontainers-floci/commit/7e441959216bb13dcc8c4a07b135d912bb9082af))
* **az:** add managed identity appServiceEnabled, appServicePath and appServiceHeaderSecret config properties ([be221f0](https://github.com/floci-io/testcontainers-floci/commit/be221f01e4fa37e011f8491225f4bd51b9957f7d))
* **az:** add Managed Identity service support ([842d38c](https://github.com/floci-io/testcontainers-floci/commit/842d38c7899efab0b51a4b068d4ae9b52c78ca68))
* **az:** add Microsoft Entra ID service support ([9a8b770](https://github.com/floci-io/testcontainers-floci/commit/9a8b770a317477cca72583e4a72d30f51e540be7))
* **az:** add parity config ([55054bd](https://github.com/floci-io/testcontainers-floci/commit/55054bdfb69a3102aa065f89542e8fa2e0586619))
* **az:** add Queue, Table, App Configuration and Email service support ([9f4ba6b](https://github.com/floci-io/testcontainers-floci/commit/9f4ba6b3f810a1f2ff89b053e5077f10a9401a92))
* **az:** add redis tlsEnabled config property ([f9bd263](https://github.com/floci-io/testcontainers-floci/commit/f9bd2633a7d1d26fd6edbe8e5adb5b9c245100e3))
* **az:** add Service Bus service support ([6afe50b](https://github.com/floci-io/testcontainers-floci/commit/6afe50b8f8d135e4477f8af2aae871b06cd17396))
* **az:** add SignalR service support ([7b56ded](https://github.com/floci-io/testcontainers-floci/commit/7b56ded6932b9f1dfc85adb3a913ec83263c2f82))
* **az:** add testcontainers-floci-az module ([8f256e5](https://github.com/floci-io/testcontainers-floci/commit/8f256e5b882018539e716d1404b40fe85e7a6ab4))
* **az:** add TlsConfig ([0730d4d](https://github.com/floci-io/testcontainers-floci/commit/0730d4d918fad751fe3c200f215a1e1efab24271))
* **az:** add Virtual Machines service support ([c4a9d3c](https://github.com/floci-io/testcontainers-floci/commit/c4a9d3c8e8138b55ac7b8a89b3f9577f189f801a))
* **bedrockagentcore:** add harnessEchoPrefix and harnessEmptyReply config properties ([8798b02](https://github.com/floci-io/testcontainers-floci/commit/8798b02b741a3fa093fcdab0228d0033053928b2))
* **cloudcontrol:** add createWorkerThreads and createQueueCapacity config properties ([b7b93df](https://github.com/floci-io/testcontainers-floci/commit/b7b93df173a3a1e48d06dd832350f43b88beb711))
* **cloudformation:** add allowStubUnsupportedResourceTypes config property ([9cd867c](https://github.com/floci-io/testcontainers-floci/commit/9cd867c02567149d50ba5c34abce27707de7f694))
* **cloudfront:** make domainSuffix optional ([9a28ace](https://github.com/floci-io/testcontainers-floci/commit/9a28acecf6c4be490b8930872e188edd0ed1c07f))
* **cloudwatchlogs:** add maxStoredEvents config property ([fb56074](https://github.com/floci-io/testcontainers-floci/commit/fb560746dfd8d69d1501cd9a96dd8d6a0407f0d9))
* **codeartifact:** add nugetImage config property ([6a152d2](https://github.com/floci-io/testcontainers-floci/commit/6a152d217fd29b4d8f1e0d8d653036cf63d90cff))
* **codepipeline:** add sourcePollIntervalMs config property ([e15a0d6](https://github.com/floci-io/testcontainers-floci/commit/e15a0d69d8837bd34b03ef471cee533e5ae2cecb))
* **cognito:** add enforceTokenValidityLimits config property ([63f1fee](https://github.com/floci-io/testcontainers-floci/commit/63f1fee9ced031a3cf25652b7ec3460525821c46))
* **core:** add testcontainers-floci-core module ([9937a19](https://github.com/floci-io/testcontainers-floci/commit/9937a1987c75dc10caece116ecbd8b122eae4e17))
* **core:** describe emulators with CloudDescriptor and add namespace cleanup and reset() ([2ac2226](https://github.com/floci-io/testcontainers-floci/commit/2ac2226193d10a9578bd7985be47cf573cc9535d))
* **dynamodb:** add vector index timing and DynamoDB Local backend config properties ([5507407](https://github.com/floci-io/testcontainers-floci/commit/5507407ae6557144d2fa39fb52e5fb0cdf42ba7a))
* **ec2:** add image catalog, volume, resource limit and VPC network config properties ([975d5dd](https://github.com/floci-io/testcontainers-floci/commit/975d5dd200a39c5e8a9d566b463aab86715060bb))
* **ecr:** add tlsUri and preferLocalImages config properties ([2f0c250](https://github.com/floci-io/testcontainers-floci/commit/2f0c2509126b4500eb01b44af20c68a09f0a3ff6))
* **ecs:** add host volume, image pull, reconcile and task-role credential config properties ([70905dc](https://github.com/floci-io/testcontainers-floci/commit/70905dc5f8c9653c1fc7ae27220cb768fed8f5d7))
* **eks:** add defaultStorageClass config property ([b694406](https://github.com/floci-io/testcontainers-floci/commit/b69440629985ea21db4d820823a66263d7537c5f))
* **eks:** add resource limit, image template, IMDS, IRSA, pod identity, DNS and route config properties ([394fd12](https://github.com/floci-io/testcontainers-floci/commit/394fd12a641ee10b05b9dd680659672e5e73529b))
* **firehose:** add stagingBucket config property ([cf07906](https://github.com/floci-io/testcontainers-floci/commit/cf07906cca01ed78ca754da83b9b188ba579a948))
* **firehose:** update tickIntervalSeconds default to 1 ([2f132d1](https://github.com/floci-io/testcontainers-floci/commit/2f132d18741ff2f8d894ea719dc9395722ed1c0d))
* **gcp:** add BigQuery service support ([44bc973](https://github.com/floci-io/testcontainers-floci/commit/44bc97302539fe53739656a1398378b0c410c7e8))
* **gcp:** add Cloud Functions service support ([f19e736](https://github.com/floci-io/testcontainers-floci/commit/f19e73688a8b8f4a526c92f9a9ac1914bde29393))
* **gcp:** add Cloud Run service support ([9e449bb](https://github.com/floci-io/testcontainers-floci/commit/9e449bb0571c1227e446fe1d62f0239a60f1d29c))
* **gcp:** add Cloud Scheduler service support ([182db0f](https://github.com/floci-io/testcontainers-floci/commit/182db0fa6ed972f98c1a1222a8072b05b8dc4711))
* **gcp:** add Cloud SQL service support ([ab6801d](https://github.com/floci-io/testcontainers-floci/commit/ab6801d7c5648d1322105e4ff5eb882eda333751))
* **gcp:** add Cloud Storage service support ([68804bb](https://github.com/floci-io/testcontainers-floci/commit/68804bb7f659c3359b5e62b93c1b673e475a2185))
* **gcp:** add cloudrun securityOpts config property ([306173a](https://github.com/floci-io/testcontainers-floci/commit/306173ae0f8f4b145c5b96509ac1a1d493ebe76b))
* **gcp:** add Compute Engine service support ([7bb3e66](https://github.com/floci-io/testcontainers-floci/commit/7bb3e6623f3f6d5a707570bfe79dba1a23219e5f))
* **gcp:** add getEmulatorEnv() for the Google Cloud client libraries ([5106818](https://github.com/floci-io/testcontainers-floci/commit/51068189966f0b2fc7d990e8624b52d28b96f127))
* **gcp:** add GKE service support ([6637e72](https://github.com/floci-io/testcontainers-floci/commit/6637e7208b57995b548fc11cbe800bbfe14fb4e2))
* **gcp:** add IAM Credentials, STS, Secret Manager, KMS and Firebase Auth service support ([23045bb](https://github.com/floci-io/testcontainers-floci/commit/23045bbedfe7f6a9ce37ecb02f5c76ce946911a7))
* **gcp:** add IAM service support ([4536489](https://github.com/floci-io/testcontainers-floci/commit/4536489da7edacb0c7711950dedcc28dc7233beb))
* **gcp:** add Logging, Monitoring, Cloud Tasks and Eventarc service support ([4700d2e](https://github.com/floci-io/testcontainers-floci/commit/4700d2e6666c5d3afef46d28b6ef7034d12e5db7))
* **gcp:** add Managed Kafka service support ([c00eaa7](https://github.com/floci-io/testcontainers-floci/commit/c00eaa7d3d5bbe873b7afe4795e4ccb12d0c3593))
* **gcp:** add Pub/Sub, Firestore and Datastore service support ([03fd70a](https://github.com/floci-io/testcontainers-floci/commit/03fd70afd6166a25d4f5f759b08730122684b1ae))
* **gcp:** add Service Usage and Resource Manager service support ([fa9adf0](https://github.com/floci-io/testcontainers-floci/commit/fa9adf0f4eb21e3d91ce1171cadb7e1058a21f3d))
* **gcp:** add serviceusage enforcementEnabled and defaultEnabled config properties ([4dff2ef](https://github.com/floci-io/testcontainers-floci/commit/4dff2ef79d4df28124b55e54a2b4cf648f5c40c6))
* **gcp:** add testcontainers-floci-gcp module ([d01afb2](https://github.com/floci-io/testcontainers-floci/commit/d01afb26cd563b751d2ec72ebdd48a53b91b4841))
* **gcp:** add TlsConfig ([ffae635](https://github.com/floci-io/testcontainers-floci/commit/ffae6358f57d7a0d552dce82ae13070a30e1dd55))
* **gcp:** make compute regions optional ([97588a0](https://github.com/floci-io/testcontainers-floci/commit/97588a0bffc9dd5226bbdff02fbc6f16ca2c2fd0))
* **glue:** add jobRunDurationSeconds and crawlerRunDurationSeconds config properties ([ea4249b](https://github.com/floci-io/testcontainers-floci/commit/ea4249bf0998809fd87cc657223964c3880f3d57))
* **init-hooks:** add dir config property ([4ae5a19](https://github.com/floci-io/testcontainers-floci/commit/4ae5a1925010fc730fd0d132b72f659876dff737))
* **iot:** add ruleSqlStrict, endpointAddress and mqttTlsPort config properties ([a2ccebe](https://github.com/floci-io/testcontainers-floci/commit/a2ccebefae993625f19d3c5b703d0223a1bdd2c2))
* **kinesis:** add listShardsNextTokenTtlMillis config property ([0ef0964](https://github.com/floci-io/testcontainers-floci/commit/0ef09642b0031753e0638cbcd85e96417a2fa5be))
* **lambda:** add runtimeImages, durableSweepEnabled and durableSweepIntervalSeconds config properties ([6739362](https://github.com/floci-io/testcontainers-floci/commit/673936286dd2d2b7df75b029a591565e9138864e))
* **lambda:** add warm pool, async retry, architecture and layer config properties ([cc491f9](https://github.com/floci-io/testcontainers-floci/commit/cc491f9fc452dd5b4cd195c83138ee5521c9dfe8))
* **msk:** add bootstrapHostname config property ([cac9056](https://github.com/floci-io/testcontainers-floci/commit/cac905674486b532a0ca339a776d380a16590592))
* **oci:** add AuthConfig ([6480fe0](https://github.com/floci-io/testcontainers-floci/commit/6480fe03ab8e339ed5c2c1ca97c521a31ce52f2f))
* **oci:** add Functions service support ([c39209e](https://github.com/floci-io/testcontainers-floci/commit/c39209ed1edc48b72c72c1e30ef04ab211c40c45))
* **oci:** add getConfigProfile() for the OCI SDK's file-based authentication ([2f5cb03](https://github.com/floci-io/testcontainers-floci/commit/2f5cb0326067b62c1694f123ccffe02f3ef21746))
* **oci:** add Identity, KMS and Vault service support ([66e77b1](https://github.com/floci-io/testcontainers-floci/commit/66e77b1b53e868fe40a5eb9fcd26fe73e6ac5da2))
* **oci:** add Object Storage, Queue and Streaming service support ([009f227](https://github.com/floci-io/testcontainers-floci/commit/009f2274846335776d10fa378e21b337f62a6cab))
* **oci:** add OKE kubeconfigAuth and readyTimeoutSeconds config properties ([662fd69](https://github.com/floci-io/testcontainers-floci/commit/662fd69873e61450d8ab691b1805f9c22c1c9a39))
* **oci:** add OKE service support ([2cca0b9](https://github.com/floci-io/testcontainers-floci/commit/2cca0b988b8ba07fba5e0d1a4112ee6f1d12150f))
* **oci:** add strictCompartments identity config property ([56d233a](https://github.com/floci-io/testcontainers-floci/commit/56d233a184602f1a0384aef643bbbf7213397a5b))
* **oci:** add testcontainers-floci-oci module ([d96bf07](https://github.com/floci-io/testcontainers-floci/commit/d96bf07984e888fdbd7f00e7a7c9990672a85b60))
* **oci:** add TlsConfig ([26aee09](https://github.com/floci-io/testcontainers-floci/commit/26aee096bdc856ac99b51aaa3c81ab1864b1f1b7))
* **opensearch:** add dataVolume config property ([1916cd7](https://github.com/floci-io/testcontainers-floci/commit/1916cd7f10bef4e6e013ca24bacec6c1cf77150c))
* **pipes:** add Kafka REST bridge config properties ([8d9c2e7](https://github.com/floci-io/testcontainers-floci/commit/8d9c2e7ed5cc40ce23851d17d179d0f329250dc6))
* **pipes:** update kafkaRestBridgeHostPortsCount default to 10 ([976f886](https://github.com/floci-io/testcontainers-floci/commit/976f886e048298d7b776896b369327ff08eb1941))
* **rds-data:** add databaseResumingExceptionEnabled config property ([d9fd534](https://github.com/floci-io/testcontainers-floci/commit/d9fd534997b67abb36c68aac9916ee4e344b75d7))
* **rds:** add SQL Server image, IAM token binding, proxy bound and Aurora auto-pause config properties ([0d8add4](https://github.com/floci-io/testcontainers-floci/commit/0d8add45bc21cc8e39df7db073428fc4fbc81fc8))
* **redshift-data:** add maxConcurrentStatements, queueCapacity and shutdownTimeoutSeconds config properties ([93ee54f](https://github.com/floci-io/testcontainers-floci/commit/93ee54feb692eb97e838cc720a3a7e5cce6b3171))
* **redshift:** add spectrumMaxRows config property ([df108c2](https://github.com/floci-io/testcontainers-floci/commit/df108c2a8ae730f429fffd2d6964de82b75c45f4))
* **redshift:** add zero-ETL poll interval, credential duration and proxy bound config properties ([b1eafd4](https://github.com/floci-io/testcontainers-floci/commit/b1eafd474327e0774a47e54a9aa020d50c6e2988))
* remove spring-boot-testcontainers-floci module ([#405](https://github.com/floci-io/testcontainers-floci/issues/405)) ([96b92fa](https://github.com/floci-io/testcontainers-floci/commit/96b92fa38c101f424d022cbb4fbc0e3d958447ed))
* rename the AWS module to testcontainers-floci-aws and add a BOM ([af8e1a9](https://github.com/floci-io/testcontainers-floci/commit/af8e1a99d5323f5e578fec327509755c42f545f9))
* **route53:** add vpcAssociationControlPlaneDelayMs config property ([f7a83db](https://github.com/floci-io/testcontainers-floci/commit/f7a83db7b4d2026d032240d5c50c46e27b39af64))
* **s3:** add lifecycleSweepEnabled and lifecycleSweepIntervalSeconds config properties ([afc9a12](https://github.com/floci-io/testcontainers-floci/commit/afc9a122fd9bcd5a88b3fb36fef73a7740bfe634))
* **secretsmanager:** add scheduledRotationEnabled and rotationTickSeconds config properties ([acba6db](https://github.com/floci-io/testcontainers-floci/commit/acba6db0ffc646ae6f2bd20cc603917042faf482))
* **security:** add allowPrivateJwtTargets and allowUnsafeNetworkExposure config properties ([6945652](https://github.com/floci-io/testcontainers-floci/commit/6945652391109aa2276c67ee13ee7794b531bf14))
* **sqs:** add receiptHandleSecret config property ([23a69c4](https://github.com/floci-io/testcontainers-floci/commit/23a69c46fb6300f7321c5227dd5f8bcf78d8c29a))
* **stepfunctions:** add maxWaitSeconds config property ([b259db3](https://github.com/floci-io/testcontainers-floci/commit/b259db3fbda9327c8c6028f9e944aa2cd8bea96b))
* **timestreaminfluxdb:** update hostPortsCount default to 10 ([ee15165](https://github.com/floci-io/testcontainers-floci/commit/ee15165a05dbf849d06bb7520de92db4cca6f8b1))
* **tls:** default the extra HTTPS port of Azure, GCP and OCI to 0 ([9162f7a](https://github.com/floci-io/testcontainers-floci/commit/9162f7ab71cf9aa0ff4e85e588178873e2b563e1))


### Bug Fixes

* **batch:** require the Docker socket only in the docker runner mode ([f944e8c](https://github.com/floci-io/testcontainers-floci/commit/f944e8c0abab8b9ab32108678955b22bc818ac88))
* **controltower:** create a landing zone in ControlTowerServiceTest ([49d503c](https://github.com/floci-io/testcontainers-floci/commit/49d503c3f4ec7399602b6e50ffabe02c85f3e53a))
* create a real Secrets Manager secret in RdsDataServiceTest ([d54016a](https://github.com/floci-io/testcontainers-floci/commit/d54016acf7e267a182e3169bc353cafd9e55d3c3))
* **eks:** make EksServiceTest's bearer token pass Floci's IAM auth webhook ([deeb287](https://github.com/floci-io/testcontainers-floci/commit/deeb2872011b250683e6971649746d897566fdf9))
* ensure immutability of CloudDescriptor ([7d49ec2](https://github.com/floci-io/testcontainers-floci/commit/7d49ec2fc5805b1286faab20adc3fa969ca07e7b))
* **iot:** expose mqttTlsPort only while TLS is enabled ([ff67af1](https://github.com/floci-io/testcontainers-floci/commit/ff67af13f07f22c30c4a46aee645f57885c06a02))
* **lambda:** emit ecrBaseUri as FLOCI_SERVICES_LAMBDA_ECR_BASE_URI ([4824a64](https://github.com/floci-io/testcontainers-floci/commit/4824a64c485ed4a2a8508ddf34ad606b72b34d30))
* **oci:** pin test OCI SDK back to 3.92.1 ([eaebbd1](https://github.com/floci-io/testcontainers-floci/commit/eaebbd1aa2ca9f2b7145fc26ac8ac132217eacb7))
* **protocols:** emit maxRequestSize as FLOCI_PROTOCOLS_MAX_REQUEST_SIZE ([bf53457](https://github.com/floci-io/testcontainers-floci/commit/bf53457da1b126fd64c1c21d534a42b44ce1c96b))
* Reap Floci child resources ([3c3d42e](https://github.com/floci-io/testcontainers-floci/commit/3c3d42e75e428bdddd650a86cb5d51fcf428b256))


### Documentation

* **agents:** add step to re-check disabled tests during Floci migration ([81f8db9](https://github.com/floci-io/testcontainers-floci/commit/81f8db9eb160f6071df95b0df9b054a05f210219))
* **agents:** document the Floci config migration process ([e267e31](https://github.com/floci-io/testcontainers-floci/commit/e267e31c4de33fe472fa8930390b523b8d36cfd8))
* **agents:** reinforce no AI attribution trailers in commits/PRs ([29f1e96](https://github.com/floci-io/testcontainers-floci/commit/29f1e96e00ab30b96d304b1cf8655d3469d3650d))
* **agents:** run Floci migrations in dedicated worktrees ([bdf0b43](https://github.com/floci-io/testcontainers-floci/commit/bdf0b433226a199214c78286acbaede317b79b31))
* align Lambda, MWAA, CloudFront and TLS javadoc with Floci ([248e780](https://github.com/floci-io/testcontainers-floci/commit/248e78031c02912a83923a2c28e03b7e76699899))
* **az:** clarify that auth mode is not evaluated by Floci Azure ([387728d](https://github.com/floci-io/testcontainers-floci/commit/387728d333fd96c15f7e709ef9e7f68896582005))
* **az:** update arm defaultSubscriptionId javadoc to the subscription directory ([bf88f77](https://github.com/floci-io/testcontainers-floci/commit/bf88f7793037ed01fe5e7924a5fcf09003a4a5c7))
* **az:** wrap long javadoc lines of the service configs ([959e3e4](https://github.com/floci-io/testcontainers-floci/commit/959e3e4218b1185006dd2ed0610c186b28937a4a))
* describe aspect-based structure of config tests in AGENTS.md ([d17ebcd](https://github.com/floci-io/testcontainers-floci/commit/d17ebcd9b24950d75819241e75ad661a7d401418))
* document testcontainers-floci-core and testcontainers-floci-az ([82fdc81](https://github.com/floci-io/testcontainers-floci/commit/82fdc81664292167cbc67e5c9c0e4161d96ab343))
* fixed links to spring support in README.md ([ce4c35b](https://github.com/floci-io/testcontainers-floci/commit/ce4c35bd67e8bddb43675e0fb4002249fb002f2b))
* **gcp:** document testcontainers-floci-gcp module ([19acff6](https://github.com/floci-io/testcontainers-floci/commit/19acff639d255df603dcaed6b6a9cd2541103207))
* **gcp:** fix references in README.md ([b6f19ac](https://github.com/floci-io/testcontainers-floci/commit/b6f19acf34a56f84a634f959e772b391fb4305ff))
* ignore UiServiceConfig in Floci config migration ([1b0479c](https://github.com/floci-io/testcontainers-floci/commit/1b0479c6dce3b6420252404f883ff17481ff4445))
* list the Floci Azure directory and parity configs in AGENTS.md ([01b1fa6](https://github.com/floci-io/testcontainers-floci/commit/01b1fa6b03e759da7fa906448c611371eea10fe8))
* migrate Floci config changes only up to the latest release ([59a0191](https://github.com/floci-io/testcontainers-floci/commit/59a0191db8c79f136d1773c6a6be40c2ef870c5a))
* **oci:** document testcontainers-floci-oci module ([e30d0ca](https://github.com/floci-io/testcontainers-floci/commit/e30d0ca95188cd6124f290d8e5487e15ac8805ac))
* **oci:** fix container options table in README ([f9bbd14](https://github.com/floci-io/testcontainers-floci/commit/f9bbd144024607f465f106130fdc5212fe815601))
* **partitions:** align strict javadoc example with Floci ([1381071](https://github.com/floci-io/testcontainers-floci/commit/1381071f2ae117f942abe1a02a472818a26631e2))
* **protocols:** document maxRequestSize in megabytes, not bytes ([eb2f5b8](https://github.com/floci-io/testcontainers-floci/commit/eb2f5b8ce76e317708b7b13a83741ca05e8a10a4))
* standardize README and community files ([#439](https://github.com/floci-io/testcontainers-floci/issues/439)) ([3183bfd](https://github.com/floci-io/testcontainers-floci/commit/3183bfd862fb9c756d96913a601ae036d57f479a))


### Dependencies

* The following workspace dependencies were updated
    * io.floci:testcontainers-floci-bom bumped to 2.17.0

## [2.16.1](https://github.com/floci-io/testcontainers-floci/compare/v2.16.0...v2.16.1) (2026-09-02)


### Bug Fixes

* avoid conflicts with Spring Cloud AWS Testcontainers &gt;= v4.1.0 ([d7e5a53](https://github.com/floci-io/testcontainers-floci/commit/d7e5a5321b446e9896d9b0bcbbf617295282f795))

## [2.16.0](https://github.com/floci-io/testcontainers-floci/compare/v2.15.0...v2.16.0) (2026-09-01)


### Features

* add APS (Prometheus) service support ([5a9a4e4](https://github.com/floci-io/testcontainers-floci/commit/5a9a4e48fa8d99449ea5f17d83bab022b967e483))
* add CodeGuru Reviewer service support ([a636318](https://github.com/floci-io/testcontainers-floci/commit/a636318c4a96b0af88628d483545c53945586151))
* add Comprehend service support ([943de32](https://github.com/floci-io/testcontainers-floci/commit/943de323e21001e6c713786abf453e4ee2af816c))
* add Connect service support ([aeff7e6](https://github.com/floci-io/testcontainers-floci/commit/aeff7e67d9be833bf0b802a6c3811560b2fb33bb))
* add Control Tower service support ([9fbe953](https://github.com/floci-io/testcontainers-floci/commit/9fbe9532a5171a2abd874a3febe97a4db0eb8493))
* add EFS service support ([97af513](https://github.com/floci-io/testcontainers-floci/commit/97af513f6bd03a5f43b21881ecc17cd7f24e3066))
* add EMR Serverless service support ([a9de0a3](https://github.com/floci-io/testcontainers-floci/commit/a9de0a3ca7fad15fe055d1e92880da6758f5e5f1))
* add FIS service support ([6d801fe](https://github.com/floci-io/testcontainers-floci/commit/6d801fe5bec52fc8aabee1e5f6ca0241b9207913))
* add Lake Formation service support ([b2376ab](https://github.com/floci-io/testcontainers-floci/commit/b2376ab9c201716fdcc15fefcb0c10281e26bae3))
* add Lambda containerNamePrefix config property ([f72941b](https://github.com/floci-io/testcontainers-floci/commit/f72941bb7becf11b1187eda1282d155dcab22e7b))
* add Network Firewall service support ([57939ef](https://github.com/floci-io/testcontainers-floci/commit/57939ef663127d24256a06221355495db563dfcc))
* add Organizations service support ([8ddb862](https://github.com/floci-io/testcontainers-floci/commit/8ddb8628fc88a239e8f1be246528bbec5144891a))
* add RAM service support ([2ba2d6d](https://github.com/floci-io/testcontainers-floci/commit/2ba2d6d0bdd35903400a3ec0e55989136509d11b))
* add Redshift service support ([1b1dd87](https://github.com/floci-io/testcontainers-floci/commit/1b1dd87a0d0ef7e05a04e78be0ae7c894902834c))
* add Rekognition service support ([f33d3e0](https://github.com/floci-io/testcontainers-floci/commit/f33d3e08e8214f33e98796daf0fed1e9a38c72f4))
* add Resource Explorer v2 service support ([2cf1773](https://github.com/floci-io/testcontainers-floci/commit/2cf177307992f67f12271319a8c3dd715be16adb))
* add Route 53 Resolver service support ([f51e75a](https://github.com/floci-io/testcontainers-floci/commit/f51e75aa0da7d6430b2b93cce87731466c8944ff))
* add Service Catalog service support ([a1bc222](https://github.com/floci-io/testcontainers-floci/commit/a1bc222e179c01f173447d23320b91ce352e81b3))
* add Service Quotas service support ([27431b2](https://github.com/floci-io/testcontainers-floci/commit/27431b273dac6c44e275672a5a893aa5d868eecf))
* add SSO Admin service support ([1465b7e](https://github.com/floci-io/testcontainers-floci/commit/1465b7e8b2240d8eda8f88eab8cb16441e704a6d))
* **ai:** add aiMockConfigFile config property to FlociContainer ([caeddc1](https://github.com/floci-io/testcontainers-floci/commit/caeddc10435913f1b6e5f5190086fa94f9975593))
* **cloudformation:** add allowStubLambdaCode config property ([ebb2d2d](https://github.com/floci-io/testcontainers-floci/commit/ebb2d2d60af3d88c44e79cbf7d4389d0ff81171e))
* **ec2:** add containerIpsRoutable config property ([18b605b](https://github.com/floci-io/testcontainers-floci/commit/18b605bc339ae1562ce594e89ed94c3faf484e90))
* **elasticache:** add clusterAnnounceHostname config property ([43454da](https://github.com/floci-io/testcontainers-floci/commit/43454da4abe209a83973e4bc74d816c858cfd9aa))
* **s3:** add globalBucketNamespace config property ([6faf023](https://github.com/floci-io/testcontainers-floci/commit/6faf023eacc21ea0dbe43c52bf24aef0d044992e))
* **stepfunctions:** add mockConfig for Step Functions Local mock file ([9989210](https://github.com/floci-io/testcontainers-floci/commit/9989210bb6ef6dd767a61f5b96b4563f9522dc55))
* wire Transcribe service into FlociContainer ([461986d](https://github.com/floci-io/testcontainers-floci/commit/461986d07bade2a7e8aa5381b57c477bd6a26823))


### Bug Fixes

* Added missing service config accessors for CloudFront and ConfigService ([22aac4f](https://github.com/floci-io/testcontainers-floci/commit/22aac4f19fbe5b4e3ab71358b0df07012dc9c65a))
* **lambda:** move Runtime API default port pool to 12000-12499 ([4f0706f](https://github.com/floci-io/testcontainers-floci/commit/4f0706fde28b51b71e5c3a291b84c067484c9b0f))
* mount Docker socket only when a service needs it ([02ae923](https://github.com/floci-io/testcontainers-floci/commit/02ae9236464fd2b0f17e8f6088a2c5ea9ada8aa2)), closes [#223](https://github.com/floci-io/testcontainers-floci/issues/223)
* **rds:** configure reachable endpoints ([c12394c](https://github.com/floci-io/testcontainers-floci/commit/c12394c6b30c8bf6a71b1e47a1534153ea191f2f))
* **release:** Allow manual dispatch to publish/scan an existing tag ([0381b41](https://github.com/floci-io/testcontainers-floci/commit/0381b41d476440ffc7798e2e5b002e5022fdf2e7))
* **release:** Allow manual dispatch to publish/scan an existing tag ([aaa1b7a](https://github.com/floci-io/testcontainers-floci/commit/aaa1b7a90e8d0c3659f19def11b15ee63b3ca0d1))
* update CODEOWNERS to include cfranzen ([135ddb4](https://github.com/floci-io/testcontainers-floci/commit/135ddb4b308d6c46f6ce07ffac495d52a7c8c84c))


### Documentation

* add MAINTAINERS.md and CODEOWNERS ([e116c5c](https://github.com/floci-io/testcontainers-floci/commit/e116c5c6ada8613ed82287834cf4348c3cc13436))

## [2.15.0](https://github.com/floci-io/testcontainers-floci/compare/v2.14.0...v2.15.0) (2026-08-18)


### Features

* **config:** Add AuthConfig and InitHooksConfig ([429eeca](https://github.com/floci-io/testcontainers-floci/commit/429eeca33ba761e8eefc64971a3ba3201844ecaa))
* **config:** Add CloudHsmV2Config ([0306d3e](https://github.com/floci-io/testcontainers-floci/commit/0306d3e69a0897d4b8598a2088eee871d6b14ff9))
* **config:** Add dockerNetwork to MemoryDbConfig ([b0b1960](https://github.com/floci-io/testcontainers-floci/commit/b0b1960ef3b467a5b677c3f6c3d65616970ce3b1))
* **config:** Add GuardDutyConfig ([51f13eb](https://github.com/floci-io/testcontainers-floci/commit/51f13eb812d967ce15d5eae1e9315acb1e2faec8))
* **config:** Add maxRequestSize to ProtocolsConfig ([1a34b7f](https://github.com/floci-io/testcontainers-floci/commit/1a34b7fc5824c50abd06c827cfff60ec2a7c86b6))
* **config:** Add tickIntervalSeconds and flushRecordCount to FirehoseConfig ([60cd6ea](https://github.com/floci-io/testcontainers-floci/commit/60cd6eaaf42dc4ab2bf0130b2e48aa51b454a809))
* **config:** Add TranscribeConfig ([68dba8a](https://github.com/floci-io/testcontainers-floci/commit/68dba8ac3e4f4bb54d2ca02ba2a2fa0f99a86797))
* **protocols:** Added support for configuration property rejectUnknownServiceScope ([2e2d23d](https://github.com/floci-io/testcontainers-floci/commit/2e2d23df018037f80341683b572737c9fb107ac6))
* **services:** Add allowedPrivateOriginHosts option to CloudFront config ([f23b58f](https://github.com/floci-io/testcontainers-floci/commit/f23b58fec539c11961eeb21d5f51f3b0d9890a30))
* **services:** Add awsFaithfulPrivateIp to Ec2Config ([1c65500](https://github.com/floci-io/testcontainers-floci/commit/1c655009bfc779dbacaf3446b18e23d28903e5d2))
* **services:** Add Bedrock AgentCore and Bedrock AgentCore Control services ([d12249c](https://github.com/floci-io/testcontainers-floci/commit/d12249c561dcb63192218860bb484a50631eb291))
* **services:** Add disableCni option to EKS config ([a733556](https://github.com/floci-io/testcontainers-floci/commit/a73355630882f712cbf933edfcc5204eecc7b7b0))
* **services:** Add ecrBaseUri to LambdaConfig ([8b573c1](https://github.com/floci-io/testcontainers-floci/commit/8b573c1aa799e1eccc6fc8d38e59282473da432e))
* **services:** Add extraHosts option to Lambda config ([c0c96aa](https://github.com/floci-io/testcontainers-floci/commit/c0c96aa09e5339bfa56d004108b06e85b736a068))
* **services:** Add proxy backend options to Bedrock Runtime config ([98a951a](https://github.com/floci-io/testcontainers-floci/commit/98a951a0b21e0d2dd6f05247737c36ed73864f37))
* **services:** Added accountAlias option to IAM config ([6b1c5ce](https://github.com/floci-io/testcontainers-floci/commit/6b1c5ce59acafd02d50166964690d30cd625c3d3))
* **services:** Added allowPlaintextHttp option to Step Functions config ([f5f8103](https://github.com/floci-io/testcontainers-floci/commit/f5f810333feb59ceae6c1bde83564cc56d4d92a0))
* **services:** Added flushIntervalSeconds option to CloudTrail config ([73bc143](https://github.com/floci-io/testcontainers-floci/commit/73bc14330b5e214969dfa1dfe8b500b6aea8ec30))
* **services:** Added support for Application Auto Scaling ([cc03f9c](https://github.com/floci-io/testcontainers-floci/commit/cc03f9c5973cfb7db7a239308d99feaf31e89a6a))
* **services:** Added support for CloudWatch RUM (Real User Monitoring) ([d8279f1](https://github.com/floci-io/testcontainers-floci/commit/d8279f167ade772cfa6090bfc0de4d850ecbfbaa))
* **services:** Added support for Kinesis Analytics (Managed Service for Apache Flink) ([ff683f9](https://github.com/floci-io/testcontainers-floci/commit/ff683f9bea477d61c9f8e1aad457630776ee8746))
* **services:** Added support for MWAA (Managed Workflows for Apache Airflow) ([9681d36](https://github.com/floci-io/testcontainers-floci/commit/9681d365f9cc3784a5213e2fd4db42f5d02bdfbd))
* **services:** Added support for S3 Tables ([1cada0e](https://github.com/floci-io/testcontainers-floci/commit/1cada0e19f6fa0d4a16f9d13882ee8b2c19a8b7c))
* **services:** Added support for SWF (Simple Workflow Service) ([6281f3f](https://github.com/floci-io/testcontainers-floci/commit/6281f3f191a0f005c8e9bd71d7ccdff3f9872fb4))
* **services:** Make RDS default DB images optional, add endpointHost option ([fb7b187](https://github.com/floci-io/testcontainers-floci/commit/fb7b1877f410eb3c07bc632fc21976bbf6028535))


### Bug Fixes

* **config:** Remove keepRunningOnShutdown from MwaaConfig ([ef86706](https://github.com/floci-io/testcontainers-floci/commit/ef86706c87b84f63ec8e633a38c9e1085a0d3a7a))
* **release:** Skip snapshot-bump PRs in release-please ([26beaa8](https://github.com/floci-io/testcontainers-floci/commit/26beaa8c2f4eb732b7f8457961d4307f7b688d79))
* **release:** Skip snapshot-bump PRs in release-please ([ec70117](https://github.com/floci-io/testcontainers-floci/commit/ec701177a7c62fabf7312ac8afe5f4ff79169aa9))
* **test:** Add required networkConfiguration to AgentCore runtime creation ([d5e2dee](https://github.com/floci-io/testcontainers-floci/commit/d5e2dee25822e8da7a9c956c15bf4dc3023ea269))


### Documentation

* **lambda:** Clarify awsConfigPath credential fallback behavior ([8768546](https://github.com/floci-io/testcontainers-floci/commit/876854647a141e516bcb1a97816c62aa9111fc16))

## [2.14.0](https://github.com/floci-io/testcontainers-floci/compare/v2.13.0...v2.14.0) (2026-08-15)


### Features

* Stop Floci gracefully ([45a4741](https://github.com/floci-io/testcontainers-floci/commit/45a4741fb89c36b15e7655c2adf86e21558d7a76))



## [2.13.0](https://github.com/floci-io/testcontainers-floci/compare/v2.12.0...v2.13.0) (2026-07-27)


### Bug Fixes

* **services:** Ensure multiple calls configuring the same service do not override each other. ([77cc40c](https://github.com/floci-io/testcontainers-floci/commit/77cc40c35403f3f7830adcf96e5c6b9b93c39c4e))


### Features

* **services:** Add method to disableAllServices() ([0b0c09b](https://github.com/floci-io/testcontainers-floci/commit/0b0c09b742d41d41a32ad2267209721eb86a8302))



## [2.12.0](https://github.com/floci-io/testcontainers-floci/compare/v2.11.0...v2.12.0) (2026-07-24)


### Bug Fixes

* clean up container-owned storage ([5d89985](https://github.com/floci-io/testcontainers-floci/commit/5d89985176dfd8df168ead0b399df8336f1c77bd))
* **lambda:** Fixed port selection in LambdaConfig tests as it conflicts with default MSK ports ([43ab90e](https://github.com/floci-io/testcontainers-floci/commit/43ab90eacadee3ce1132df621b3ef731dd0173af))
* **neptune:** Reduce default amount of Neptunes exposed ports to 10 (partial fix for [#250](https://github.com/floci-io/testcontainers-floci/issues/250)) ([f234b1f](https://github.com/floci-io/testcontainers-floci/commit/f234b1f291af0af389306c25eeaf04f7822e7ee1))


### Features

* **appsync:** Added support for configuration properties schemaWorkerThreads and schemaWorkerShutdownTimeoutSeconds ([bdfe752](https://github.com/floci-io/testcontainers-floci/commit/bdfe7521181e930422a3db36b2043672c7109de9))
* **cloudwatch:** Added support for configuration property queryCompletionDelayMs ([672efcf](https://github.com/floci-io/testcontainers-floci/commit/672efcf3a4bce56b723fb73aa1d77750cb1a5511))
* **ec2:** Added support for publishing security-group ports ([f65de45](https://github.com/floci-io/testcontainers-floci/commit/f65de45cb43bcaef0d19c1c90330a5c1037da05d))
* **eks:** Added support for configuration property ecrRegistryMirror ([2980907](https://github.com/floci-io/testcontainers-floci/commit/2980907d4eb1dd6f4933157d2633a94bab6b244f))
* **msk:** Added support for Kafka port range in MSK service config ([0d7321c](https://github.com/floci-io/testcontainers-floci/commit/0d7321ce9ec415f6635eef09592a91b72ddcd2b0))
* **neptune:** Added support for Neo4j config in Neptune ([6f37b5e](https://github.com/floci-io/testcontainers-floci/commit/6f37b5ec0b964af1221435ae2413ac30aed9bfd4))
* **protocols:** Added support for Floci's protocols configuration ([6c1e04f](https://github.com/floci-io/testcontainers-floci/commit/6c1e04ffbf3cdbaf1bfd9dab76d843800fd4130c))
* **rds:** Added mock-support for RDS service ([1f6af4d](https://github.com/floci-io/testcontainers-floci/commit/1f6af4d7eb6c7d6d84c71e5affeee3c9d9b81506))
* **s3:** Added support for S3 enforce auth configuration ([b6796c0](https://github.com/floci-io/testcontainers-floci/commit/b6796c0305e9e7de580980dc60bc3c75aacb23b7))
* **security:** Added support for config option corsAllowPrivateNetwork ([8cae39e](https://github.com/floci-io/testcontainers-floci/commit/8cae39e55a6bcb7505085a2f2296bfb78ae97171))
* **services:** Added support for IoT Core (+ MQTT), IoT Data Plane, Lightsail, Cloud Control, S3 Vectors, Elastic Beanstalk, CodePipeline, Amazon MQ and MemoryDB ([99ac1b1](https://github.com/floci-io/testcontainers-floci/commit/99ac1b1a49cdf1666bc82196b38e2dd45435f175))
* **tls:** Added support for configuration property awsHttpsPort ([e80ab4f](https://github.com/floci-io/testcontainers-floci/commit/e80ab4f9bc94b670cd5ec5539ac70658fc4f8495))



## [2.11.0](https://github.com/floci-io/testcontainers-floci/compare/v2.10.0...v2.11.0) (2026-06-19)


### Features

* **iam:** Added support for IAM property seedDeployerPrincipal ([2f05a08](https://github.com/floci-io/testcontainers-floci/commit/2f05a086ce7f197b37b150a00b8d5b46bfc87821))
* **services:** Added support for AWS Batch, DocumentDB, EMR, RDS Data and WAV V2. ([7a3a4ff](https://github.com/floci-io/testcontainers-floci/commit/7a3a4ffb8449f5d209f68c36e4ae9963fd3104e6))
* **sqs:** Changed default value of SQS maxMessageSize to 1048576 ([b9c2c34](https://github.com/floci-io/testcontainers-floci/commit/b9c2c345526c59dd3d82cf1b4c04849052c89c75))



## [2.10.0](https://github.com/floci-io/testcontainers-floci/compare/v2.9.0...v2.10.0) (2026-06-18)


### Features

* **cloudmap:** added support for AWS CloudMap ([78ffc57](https://github.com/floci-io/testcontainers-floci/commit/78ffc57a48b0ed815e32b68b01d17403bb28f2bd))
* **cloudtrail:** added support for AWS CloudTrail ([e65b505](https://github.com/floci-io/testcontainers-floci/commit/e65b505adf2ad47d63540541d12e68053c532b97))
