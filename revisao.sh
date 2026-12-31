#!/usr/bin/env bash
# Amostra de decisões do modo sombra para revisão humana (ADR-0004).
#   ./revisao.sh sortear <traces.jsonl> <pasta de saída> <semente> [pasta de amostra anterior...]
#   ./revisao.sh avaliar <pasta>
# Os traces e a pasta de saída precisam ficar fora de qualquer repositório Git.
set -euo pipefail
root="$(cd "$(dirname "$0")" && pwd)"
(cd "$root" && ./mvnw -q -B -T 1C -pl benchmark -am package -DskipTests) >&2
exec java -cp "$root/benchmark/target/benchmark.jar" io.github.marcosaalbanojunior.verifier.benchmark.review.ReviewMain "$@"
