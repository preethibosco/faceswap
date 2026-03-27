#!/usr/bin/env bash
# run_tests.sh -- Build the P1 checker then run all BuritoJava test cases.
#
# Each TCn.java is a BuritoJava *source* file; it is fed via stdin to our
# compiled checker (java P1) exactly as the assignment specifies:
#
#   java P1 < TCn.java
#
# The checker's stdout is compared against Test/output_TCn.txt.
#
# Usage:
#   ./run_tests.sh              # build checker, then test
#   ./run_tests.sh --no-compile # skip build (use existing .class files)
#   ./run_tests.sh --compile-only

P1_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
TEST_DIR="$P1_DIR/Test"

# ── ANSI colours (only when writing to a real terminal) ──────────────────────
if [ -t 1 ]; then
    GRN="\033[0;32m" RED="\033[0;31m" YLW="\033[0;33m"
    BLD="\033[1m"    RST="\033[0m"
else
    GRN="" RED="" YLW="" BLD="" RST=""
fi

# ── Argument parsing ──────────────────────────────────────────────────────────
DO_COMPILE=true
DO_TEST=true
for arg in "$@"; do
    case "$arg" in
        --no-compile)   DO_COMPILE=false ;;
        --compile-only) DO_TEST=false ;;
        *) echo "Unknown argument: $arg"; exit 1 ;;
    esac
done

# ── Step 1: Build the P1 checker (NOT the test cases) ────────────────────────
if $DO_COMPILE; then
    echo -e "${BLD}=== Building P1 checker ===${RST}"
    echo "    (compiling P1.java, DataFlowState.java, DataFlowVariableVisitor.java,"
    echo "     BuritoJavaParser.java, syntaxtree/*.java, visitor/*.java)"
    echo ""

    # Only compiler sources -- TC*.java files are BuritoJava inputs, not javac sources
    mapfile -t SOURCES < <(
        find "$P1_DIR" -maxdepth 1 -name "*.java" ! -name "TC*.java"
        find "$P1_DIR/syntaxtree" -name "*.java"
        find "$P1_DIR/visitor"    -name "*.java"
    )

    if javac -cp "$P1_DIR" "${SOURCES[@]}"; then
        echo -e "${GRN}Build successful.${RST}"
    else
        echo -e "${RED}Build FAILED. Aborting.${RST}"
        exit 1
    fi
    echo ""
fi

$DO_TEST || exit 0

# ── Step 2: Run every TCn.java through the P1 checker ────────────────────────
echo -e "${BLD}=== Test Results ===${RST}"
echo ""

PASS=0 FAIL=0 SKIP=0
FAILED_CASES=()

while IFS= read -r tc_file; do
    tc_name="$(basename "$tc_file" .java)"
    expected_file="$TEST_DIR/output_${tc_name}.txt"

    if [ ! -f "$expected_file" ]; then
        echo -e "  ${YLW}[${tc_name}] SKIP${RST}  (no expected output file)"
        SKIP=$((SKIP + 1))
        continue
    fi

    # Feed the BuritoJava source file as stdin to our checker.
    # Capture stdout only; suppress stderr (parse/JVM errors go there).
    actual="$(java -cp "$P1_DIR" P1 < "$tc_file" 2>/dev/null)" || true

    # Strip trailing whitespace and CR so comparison is whitespace-clean
    actual_norm="$(printf '%s' "$actual"  | sed 's/[[:space:]]*$//' | tr -d '\r')"
    expected_norm="$(sed 's/[[:space:]]*$//' "$expected_file" | tr -d '\r')"

    if [ "$actual_norm" = "$expected_norm" ]; then
        echo -e "  ${GRN}PASS${RST}  [$tc_name]"
        PASS=$((PASS + 1))
    else
        echo -e "  ${RED}FAIL${RST}  [$tc_name]"
        echo -e "         expected : ${BLD}${expected_norm}${RST}"
        echo -e "         actual   : ${BLD}${actual_norm}${RST}"
        FAIL=$((FAIL + 1))
        FAILED_CASES+=("$tc_name")
    fi

done < <(find "$TEST_DIR" -maxdepth 1 -name 'TC*.java' | sort -V)

# ── Summary ───────────────────────────────────────────────────────────────────
echo ""
echo -e "${BLD}=== Summary ===${RST}"
printf "  %-10s %d\n" "PASSED:"  "$PASS"
printf "  %-10s %d\n" "FAILED:"  "$FAIL"
printf "  %-10s %d\n" "SKIPPED:" "$SKIP"
printf "  %-10s %d\n" "TOTAL:"   "$((PASS + FAIL + SKIP))"

if [ "${#FAILED_CASES[@]}" -gt 0 ]; then
    echo ""
    echo -e "${RED}${BLD}Failed:${RST}"
    for fc in "${FAILED_CASES[@]}"; do
        echo -e "  ${RED}• $fc${RST}"
    done
fi

echo ""
if [ "$FAIL" -eq 0 ]; then
    echo -e "${GRN}${BLD}All tests passed.${RST}"
    exit 0
else
    echo -e "${RED}${BLD}${FAIL} test(s) failed.${RST}"
    exit 1
fi
