# warranty-claims-svc

> **Fictional service.** This repository is part of a security remediation demo. The company, vehicles, VINs (WMI `ZZZ`), people and secrets in it are all synthetic.

Receives and decides warranty claims raised by service centres, and serves the DTC snapshot and service-visit logs attached to a vehicle.

Owner: Warranty Systems (`#warranty-systems`). Java 17, Spring Boot 3, Maven, in-memory store.

## Endpoints

| Method | Path | Description |
|---|---|---|
| GET | `/healthz` | Liveness |
| GET | `/v1/claims?vin=` | Claims, optionally for one vehicle |
| POST | `/v1/claims` | Submit a claim `{vin, component, dtcCode, odometerKm, description}` |
| GET | `/v1/claims/{id}` | One claim |
| POST | `/v1/claims/{id}/decision` | Approve or reject `{status, note}` |
| GET | `/v1/vehicles/{vin}/logs` | Diagnostic log files for a vehicle |
| GET | `/v1/vehicles/{vin}/logs/download?name=` | Download one diagnostic log |

## Development

```sh
make run      # serves on :8082 (PORT, LOG_DIR override)
make test
make lint
make docker
make sec-evidence   # security fix evidence, see security-remediation
```

```sh
curl "http://localhost:8082/v1/vehicles/ZZZEV1A27RA000101/logs/download?name=bms.log"
```
