#!/usr/bin/env bash
set -euo pipefail

BASE="${API_BASE:-http://localhost:8080}"
PASS=0
FAIL=0

green() { printf '\033[32m%s\033[0m\n' "$*"; }
red()   { printf '\033[31m%s\033[0m\n' "$*"; }
blue()  { printf '\033[34m%s\033[0m\n' "$*"; }
hr()    { printf '%s\n' "────────────────────────────────────────"; }

check() {
  local label="$1"
  local status="$2"
  local expected="${3:-200}"
  if [ "$status" -eq "$expected" ]; then
    green "  PASS [$status] $label"
    PASS=$((PASS + 1))
  else
    red   "  FAIL [$status] $label  (expected $expected)"
    FAIL=$((FAIL + 1))
  fi
}

# ── Health ────────────────────────────────────────────────────────────────────
hr
blue "HEALTH"
hr
STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/actuator/health")
check "GET /actuator/health" "$STATUS"
curl -s "$BASE/actuator/health" | jq .
echo

# ── Seed ──────────────────────────────────────────────────────────────────────
hr
blue "SEED"
hr
STATUS=$(curl -s -o /dev/null -w "%{http_code}" -X POST "$BASE/api/v1/admin/seed")
check "POST /api/v1/admin/seed" "$STATUS"
curl -s -X POST "$BASE/api/v1/admin/seed" | jq .
echo

# ── Admin: manual ingestion (async) ───────────────────────────────────────────
hr
blue "INGESTION (async — returns 202)"
hr

STATUS=$(curl -s -o /dev/null -w "%{http_code}" -X POST "$BASE/api/v1/admin/ingest?source=realestate&state=VIC")
check "POST /api/v1/admin/ingest?source=realestate&state=VIC" "$STATUS" 202
curl -s -X POST "$BASE/api/v1/admin/ingest?source=realestate&state=VIC" | jq .
echo

STATUS=$(curl -s -o /dev/null -w "%{http_code}" -X POST "$BASE/api/v1/admin/ingest?source=domain&state=VIC")
check "POST /api/v1/admin/ingest?source=domain&state=VIC" "$STATUS" 202
curl -s -X POST "$BASE/api/v1/admin/ingest?source=domain&state=VIC" | jq .
echo

# ── Search ────────────────────────────────────────────────────────────────────
hr
blue "SEARCH"
hr

STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/api/v1/properties/search?state=VIC")
check "GET /search?state=VIC" "$STATUS"
SEARCH_VIC=$(curl -s "$BASE/api/v1/properties/search?state=VIC")
echo "$SEARCH_VIC" | jq .
echo

STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/api/v1/properties/search?state=NSW")
check "GET /search?state=NSW" "$STATUS"
curl -s "$BASE/api/v1/properties/search?state=NSW" | jq .
echo

STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/api/v1/properties/search?state=VIC&suburb=Melbourne")
check "GET /search?state=VIC&suburb=Melbourne" "$STATUS"
curl -s "$BASE/api/v1/properties/search?state=VIC&suburb=Melbourne" | jq .
echo

STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/api/v1/properties/search?state=VIC&weeklyRentMin=400&weeklyRentMax=700")
check "GET /search?weeklyRentMin=400&weeklyRentMax=700" "$STATUS"
curl -s "$BASE/api/v1/properties/search?state=VIC&weeklyRentMin=400&weeklyRentMax=700" | jq .
echo

STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/api/v1/properties/search?state=VIC&bedroomsMin=2&bathroomsMin=1")
check "GET /search?bedroomsMin=2&bathroomsMin=1" "$STATUS"
curl -s "$BASE/api/v1/properties/search?state=VIC&bedroomsMin=2&bathroomsMin=1" | jq .
echo

STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/api/v1/properties/search?state=VIC&propertyType=HOUSE&petFriendly=true")
check "GET /search?propertyType=HOUSE&petFriendly=true" "$STATUS"
curl -s "$BASE/api/v1/properties/search?state=VIC&propertyType=HOUSE&petFriendly=true" | jq .
echo

STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/api/v1/properties/search?state=VIC&furnished=true")
check "GET /search?furnished=true" "$STATUS"
curl -s "$BASE/api/v1/properties/search?state=VIC&furnished=true" | jq .
echo

STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/api/v1/properties/search?state=VIC&hasAirConditioning=true")
check "GET /search?hasAirConditioning=true" "$STATUS"
curl -s "$BASE/api/v1/properties/search?state=VIC&hasAirConditioning=true" | jq .
echo

STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/api/v1/properties/search?state=NSW&hasPool=true")
check "GET /search?state=NSW&hasPool=true" "$STATUS"
curl -s "$BASE/api/v1/properties/search?state=NSW&hasPool=true" | jq .
echo

STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/api/v1/properties/search?state=VIC&listedWithinDays=7")
check "GET /search?listedWithinDays=7" "$STATUS"
curl -s "$BASE/api/v1/properties/search?state=VIC&listedWithinDays=7" | jq .
echo

STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/api/v1/properties/search?state=VIC&page=0&pageSize=2&sortBy=weeklyRent")
check "GET /search?page=0&pageSize=2&sortBy=weeklyRent" "$STATUS"
curl -s "$BASE/api/v1/properties/search?state=VIC&page=0&pageSize=2&sortBy=weeklyRent" | jq .
echo

# ── Property detail ───────────────────────────────────────────────────────────
hr
blue "PROPERTY DETAIL"
hr

PROP_ID=$(echo "$SEARCH_VIC" | jq -r '.data[0].id // empty')
if [ -n "$PROP_ID" ]; then
  STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/api/v1/properties/$PROP_ID")
  check "GET /properties/$PROP_ID" "$STATUS"
  curl -s "$BASE/api/v1/properties/$PROP_ID" | jq .
else
  red "  SKIP — no VIC property ID found in search results"
  FAIL=$((FAIL + 1))
fi
echo

STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/api/v1/properties/00000000-0000-0000-0000-000000000000")
check "GET /properties/00000000-... (expect 404)" "$STATUS" 404
echo

# ── Market stats ──────────────────────────────────────────────────────────────
hr
blue "MARKET STATS"
hr

STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/api/v1/market/rent-stats?state=VIC")
check "GET /rent-stats?state=VIC" "$STATUS"
curl -s "$BASE/api/v1/market/rent-stats?state=VIC" | jq .
echo

STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/api/v1/market/rent-stats?state=VIC&propertyType=APARTMENT")
check "GET /rent-stats?state=VIC&propertyType=APARTMENT" "$STATUS"
curl -s "$BASE/api/v1/market/rent-stats?state=VIC&propertyType=APARTMENT" | jq .
echo

STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/api/v1/market/rent-stats?state=VIC&suburb=Melbourne&bedrooms=2")
check "GET /rent-stats?suburb=Melbourne&bedrooms=2" "$STATUS"
curl -s "$BASE/api/v1/market/rent-stats?state=VIC&suburb=Melbourne&bedrooms=2" | jq .
echo

STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/api/v1/market/rent-stats?state=NSW&propertyType=APARTMENT&bedrooms=2")
check "GET /rent-stats?state=NSW&propertyType=APARTMENT&bedrooms=2" "$STATUS"
curl -s "$BASE/api/v1/market/rent-stats?state=NSW&propertyType=APARTMENT&bedrooms=2" | jq .
echo

# ── Summary ───────────────────────────────────────────────────────────────────
hr
TOTAL=$((PASS + FAIL))
if [ "$FAIL" -eq 0 ]; then
  green "ALL $TOTAL TESTS PASSED"
else
  red "$FAIL/$TOTAL TESTS FAILED"
fi
hr
