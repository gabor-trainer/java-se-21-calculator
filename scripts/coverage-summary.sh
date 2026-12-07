#!/usr/bin/env sh
# Prints a Markdown table of JaCoCo coverage per package, read from the CSV report that
# `./mvnw test` writes. Usage: scripts/coverage-summary.sh [path/to/jacoco.csv]
set -eu

report="${1:-target/site/jacoco/jacoco.csv}"
if [ ! -f "$report" ]; then
    echo "No coverage report at $report; run ./mvnw test first." >&2
    exit 1
fi

awk -F, '
function pct(missed, covered) {
    total = missed + covered
    return total == 0 ? "n/a" : sprintf("%.1f%%", 100 * covered / total)
}
NR > 1 {
    pkg = $2
    if (!(pkg in seen)) { seen[pkg] = 1; order[++count] = pkg }
    im[pkg] += $4; ic[pkg] += $5; bm[pkg] += $6; bc[pkg] += $7
    lm[pkg] += $8; lc[pkg] += $9; mm[pkg] += $12; mc[pkg] += $13
    tim += $4; tic += $5; tbm += $6; tbc += $7; tlm += $8; tlc += $9; tmm += $12; tmc += $13
}
END {
    print "| Package | Instructions | Branches | Lines | Methods |"
    print "|---|---:|---:|---:|---:|"
    for (i = 1; i <= count; i++) {
        p = order[i]
        printf "| %s | %s | %s | %s | %s |\n", p, pct(im[p], ic[p]), pct(bm[p], bc[p]), pct(lm[p], lc[p]), pct(mm[p], mc[p])
    }
    printf "| **Total** | **%s** | **%s** | **%s** | **%s** |\n", pct(tim, tic), pct(tbm, tbc), pct(tlm, tlc), pct(tmm, tmc)
}' "$report"
