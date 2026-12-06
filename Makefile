MVN ?= mvn -B -q
BASE ?= origin/main
SEC_EVIDENCE ?= $(firstword $(wildcard ../security-remediation/tools/sec-evidence/sec_evidence.py) .sec-evidence-tool/tools/sec-evidence/sec_evidence.py)

.PHONY: run build test lint docker sec-evidence

run:
	$(MVN) spring-boot:run

build:
	$(MVN) -DskipTests package

test:
	$(MVN) test

lint:
	$(MVN) -DskipTests -Dmaven.compiler.showWarnings=true -Dmaven.compiler.failOnWarning=true compile

docker:
	docker build -t warranty-claims-svc:local .

sec-evidence:
	@test -f $(SEC_EVIDENCE) || git clone -q --depth 1 https://github.com/Taher13/security-remediation .sec-evidence-tool
	python3 $(SEC_EVIDENCE) --base $(BASE)
