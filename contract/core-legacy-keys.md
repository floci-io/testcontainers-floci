# Accepted legacy configuration keys

Generated from the pinned core shared aliases and each emulator's identity provider.

Names are relative to the property prefix. Canonical settings win at equal source priority; a higher-priority legacy setting can override a lower-priority bundled/default value. Expressions are expanded before numeric unit conversion. Environment spelling follows SmallRye conventions; wildcard map segments need a matching property name in another source when ambiguous.

| Emulator | Legacy key | Legacy environment | Canonical key | Canonical environment | Conversion |
|---|---|---|---|---|---|
| aws | `docker.api-timeout-seconds` | `FLOCI_DOCKER_API_TIMEOUT_SECONDS` | `docker.api-timeout` | `FLOCI_DOCKER_API_TIMEOUT` | SECONDS_TO_DURATION |
| aws | `ecr-base-uri` | `FLOCI_ECR_BASE_URI` | `services.lambda.ecr-base-uri` | `FLOCI_SERVICES_LAMBDA_ECR_BASE_URI` | NONE |
| aws | `max-request-size` | `FLOCI_MAX_REQUEST_SIZE` | `protocols.max-request-size` | `FLOCI_PROTOCOLS_MAX_REQUEST_SIZE` | NONE |
| aws | `services.docker-network` | `FLOCI_SERVICES_DOCKER_NETWORK` | `docker.network` | `FLOCI_DOCKER_NETWORK` | NONE |
| aws | `services.lambda.docker-host-override` | `FLOCI_SERVICES_LAMBDA_DOCKER_HOST_OVERRIDE` | `docker.host-override` | `FLOCI_DOCKER_HOST_OVERRIDE` | NONE |
| aws | `tls.aws-https-port` | `FLOCI_TLS_AWS_HTTPS_PORT` | `tls.https-port` | `FLOCI_TLS_HTTPS_PORT` | NONE |
| az | `services.docker-network` | `FLOCI_AZ_SERVICES_DOCKER_NETWORK` | `docker.network` | `FLOCI_AZ_DOCKER_NETWORK` | NONE |
| az | `services.functions.docker-host-override` | `FLOCI_AZ_SERVICES_FUNCTIONS_DOCKER_HOST_OVERRIDE` | `docker.host-override` | `FLOCI_AZ_DOCKER_HOST_OVERRIDE` | NONE |
| az | `storage.hybrid.flush-interval-ms` | `FLOCI_AZ_STORAGE_HYBRID_FLUSH_INTERVAL_MS` | `storage.hybrid.flush-interval` | `FLOCI_AZ_STORAGE_HYBRID_FLUSH_INTERVAL` | MILLIS_TO_DURATION |
| az | `storage.services.*.flush-interval-ms` | `FLOCI_AZ_STORAGE_SERVICES_*_FLUSH_INTERVAL_MS` | `storage.services.*.flush-interval` | `FLOCI_AZ_STORAGE_SERVICES_*_FLUSH_INTERVAL` | MILLIS_TO_DURATION |
| gcp | `services.docker-network` | `FLOCI_GCP_SERVICES_DOCKER_NETWORK` | `docker.network` | `FLOCI_GCP_DOCKER_NETWORK` | NONE |
| oci | `services.docker-network` | `FLOCI_OCI_SERVICES_DOCKER_NETWORK` | `docker.network` | `FLOCI_OCI_DOCKER_NETWORK` | NONE |
| oci | `storage.services.*.flush-interval-ms` | `FLOCI_OCI_STORAGE_SERVICES_*_FLUSH_INTERVAL_MS` | `storage.services.*.flush-interval` | `FLOCI_OCI_STORAGE_SERVICES_*_FLUSH_INTERVAL` | MILLIS_TO_DURATION |
