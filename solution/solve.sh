#!/bin/bash
# Oracle: detach the loaded preview entity before applying its temporary mutation.
set -euo pipefail

TARGET=/app/src/main/java/com/example/preview/PreviewService.java
python3 - "$TARGET" <<'PY'
from pathlib import Path
import sys

path = Path(sys.argv[1])
text = path.read_text()
needle = '        Account account = accounts.findById(accountId).orElseThrow();\n'
replacement = needle + '        entityManager.detach(account);\n'
if 'entityManager.detach(account);' not in text:
    text = text.replace('import org.springframework.stereotype.Service;\n', 'import jakarta.persistence.EntityManager;\nimport org.springframework.stereotype.Service;\n')
    text = text.replace('    private final AuditService auditService;\n', '    private final AuditService auditService;\n    private final EntityManager entityManager;\n')
    text = text.replace('    public PreviewService(AccountRepository accounts, AuditService auditService) {\n', '    public PreviewService(AccountRepository accounts, AuditService auditService, EntityManager entityManager) {\n')
    text = text.replace('        this.auditService = auditService;\n', '        this.auditService = auditService;\n        this.entityManager = entityManager;\n')
    text = text.replace(needle, replacement)
path.write_text(text)
PY
cd /app
mvn --batch-mode --no-transfer-progress package -DskipTests
bash /app/run-scenario.sh
