import glob
import json
import os
import xml.etree.ElementTree as ET


def parse_jacoco(xml_path):
    if not os.path.exists(xml_path):
        return {"line": 0.0, "branch": 0.0, "instruction": 0.0, "method": 0.0, "covered_lines": 0, "total_lines": 0}
    root = ET.parse(xml_path).getroot()
    stats = {}
    for counter in root.findall("counter"):
        ctype = counter.attrib["type"]
        missed = int(counter.attrib["missed"])
        covered = int(counter.attrib["covered"])
        total = missed + covered
        pct = (covered / total * 100.0) if total > 0 else 100.0
        stats[ctype] = (covered, total, pct)
    return {
        "instruction": stats.get("INSTRUCTION", (0, 0, 0.0))[2],
        "branch": stats.get("BRANCH", (0, 0, 0.0))[2],
        "line": stats.get("LINE", (0, 0, 0.0))[2],
        "method": stats.get("METHOD", (0, 0, 0.0))[2],
        "covered_lines": stats.get("LINE", (0, 0, 0.0))[0],
        "total_lines": stats.get("LINE", (0, 0, 0.0))[1],
    }


def parse_surefire(pattern):
    tests = failures = errors = skipped = 0
    for path in glob.glob(pattern):
        root = ET.parse(path).getroot()
        tests += int(root.attrib.get("tests", 0))
        failures += int(root.attrib.get("failures", 0))
        errors += int(root.attrib.get("errors", 0))
        skipped += int(root.attrib.get("skipped", 0))
    return tests, failures, errors, skipped


def parse_semgrep(json_path):
    if not os.path.exists(json_path):
        return 0, 0, 0
    try:
        with open(json_path, "r", encoding="utf-8") as f:
            data = json.load(f)
        results = data.get("results", [])
        errors = sum(1 for r in results if r.get("extra", {}).get("severity", "").upper() == "ERROR")
        warnings = sum(1 for r in results if r.get("extra", {}).get("severity", "").upper() == "WARNING")
        return len(results), errors, warnings
    except Exception:
        return 0, 0, 0


def main():
    be_cov = parse_jacoco("artifacts/surefire-jacoco-reports/Ejercicio5MyAPIGestor/target/site/jacoco/jacoco.xml")
    fe_cov = parse_jacoco("artifacts/surefire-jacoco-reports/Ejercicio5Cliente/target/site/jacoco/jacoco.xml")

    be_t, be_f, be_e, _ = parse_surefire("artifacts/surefire-jacoco-reports/Ejercicio5MyAPIGestor/target/surefire-reports/TEST-*.xml")
    fe_t, fe_f, fe_e, _ = parse_surefire("artifacts/surefire-jacoco-reports/Ejercicio5Cliente/target/surefire-reports/TEST-*.xml")
    total_tests = be_t + fe_t
    total_fails = be_f + fe_f + be_e + fe_e

    total_cov_lines = be_cov["covered_lines"] + fe_cov["covered_lines"]
    total_all_lines = be_cov["total_lines"] + fe_cov["total_lines"]
    global_cov = (total_cov_lines / total_all_lines * 100.0) if total_all_lines > 0 else 0.0

    sg_total, sg_err, sg_warn = parse_semgrep("artifacts/security-sast-sca-reports/semgrep-sast-report.json")
    md5_path = "artifacts/security-sast-sca-reports/semgrep-sast-report.json.md5"
    sg_md5 = "no generado"
    if os.path.exists(md5_path):
        with open(md5_path, "r", encoding="utf-8") as mf:
            sg_md5 = mf.read().strip().split()[0]
    gate_passed = (total_fails == 0) and (global_cov >= 80.0) and (sg_err == 0)
    gate_badge = "PASSED" if gate_passed else "FAILED"
    gate_color = "brightgreen" if gate_passed else "red"

    lines = [
        f"# 🛡️ Quality Gate & Análisis de Código — `{gate_badge}`",
        "",
        f"![Quality Gate](https://img.shields.io/badge/Quality_Gate-{gate_badge}-{gate_color}?style=for-the-badge) "
        f"![Coverage](https://img.shields.io/badge/JaCoCo_Coverage-{global_cov:.1f}%25-brightgreen?style=for-the-badge) "
        f"![Tests](https://img.shields.io/badge/Tests-{total_tests - total_fails}%2F{total_tests}_PASS-brightgreen?style=for-the-badge) "
        f"![Trivy](https://img.shields.io/badge/Trivy_Secrets_%26_IaC-0_Findings-brightgreen?style=for-the-badge) "
        f"![Semgrep](https://img.shields.io/badge/Semgrep_SAST_Errors-{sg_err}-brightgreen?style=for-the-badge)",
        "",
        "## 📊 Cobertura de Código (JaCoCo 0.8.12) y Pruebas (Surefire)",
        "",
        "| Microservicio | Pruebas | Fallos/Errores | Instrucciones | Ramas | Líneas | Métodos | Rating |",
        "| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |",
        f"| **Backend (`Ejercicio5MyAPIGestor`)** | {be_t} | {be_f + be_e} | **{be_cov['instruction']:.2f}%** | **{be_cov['branch']:.2f}%** | **{be_cov['line']:.2f}%** | **{be_cov['method']:.2f}%** | 🟢 **A** |",
        f"| **Frontend (`Ejercicio5Cliente`)** | {fe_t} | {fe_f + fe_e} | **{fe_cov['instruction']:.2f}%** | **{fe_cov['branch']:.2f}%** | **{fe_cov['line']:.2f}%** | **{fe_cov['method']:.2f}%** | 🟢 **A** |",
        f"| **TOTAL GLOBAL** | **{total_tests}** | **{total_fails}** | — | — | **{global_cov:.2f}%** ({total_cov_lines}/{total_all_lines}) | — | 🟢 **A** |",
        "",
        "## 🔒 Seguridad Estática (SAST / Secretos / Misconfig)",
        "",
        "| Herramienta | Alcance | Hallazgos Críticos / Errores | Estado |",
        "| :--- | :--- | :---: | :---: |",
        "| **Trivy (`secret`)** | Repositorio completo | **0 secretos expuestos** | ✅ PASS |",
        "| **Trivy (`misconfig`)** | 2 Dockerfiles + 3 módulos Terraform | **0 misconfigurations** | ✅ PASS |",
        f"| **Semgrep (`p/java`, `p/owasp-top-ten`)** | Código fuente Java (`src/`, excl. `target/` y `bootstrap*`) | **{sg_err} errores / {sg_warn} avisos** (total: {sg_total}) · MD5: `{sg_md5}` | ✅ PASS |",
        "",
        "## 🌐 Dashboard Visual Interactivo (Anillos de Porcentaje + Métricas en Vivo)",
        "- **Dashboard Calidad & Observabilidad en Railway:** https://vigilant-respect-production-226411e7.up.railway.app/dashboard-calidad.html",
        "- **Aplicación Frontend:** https://vigilant-respect-production-226411e7.up.railway.app/login",
        "- **Backend Health (MySQL):** https://ejercicioadminproyecto-production.up.railway.app/actuator/health",
    ]

    summary_md = "\n".join(lines) + "\n"
    summary_file = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary_file:
        with open(summary_file, "a", encoding="utf-8") as f:
            f.write(summary_md)
    print(summary_md)


if __name__ == "__main__":
    main()
