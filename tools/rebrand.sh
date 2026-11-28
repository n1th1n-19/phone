#!/usr/bin/env bash
# Rename Fossify -> daystack. Safe to run twice. See REBRAND.md.
# Usage: tools/rebrand.sh [repo-dir]   (default: repo that contains this script)
set -euo pipefail
cd "${1:-$(dirname "$0")/..}"

# 1. Move source directories org/fossify -> org/daystack
find . -type d -path '*/org/fossify' -not -path './.git/*' -not -path '*/build/*' | while read -r d; do
  t="$(dirname "$d")/daystack"
  if [ -e "$t" ]; then git mv "$d"/* "$t"/ && rmdir "$d" 2>/dev/null || true; else git mv "$d" "$t"; fi
done

# 1b. Rename files whose names carry the old brand
for f in $(git ls-files | grep -E "/(FossifyApp|FossifyBroadcastReceiver|FossifyThankYou)\.kt$" || true); do
  n="$(echo "$f" | sed -e 's#FossifyApp#DaystackApp#' -e 's#FossifyBroadcastReceiver#DaystackBroadcastReceiver#' -e 's#FossifyThankYou#ThankYouApp#')"
  git mv "$f" "$n"
done

# 2. Text substitutions. The third-party coordinate org.fossify:IndicatorFastScroll
#    is not touched: it is an external artifact and is an allowed grep hit.
git ls-files -z -- '*.kt' '*.java' '*.xml' '*.kts' '*.toml' '*.properties' '*.pro' '*.yml' \
 | xargs -0 grep -lIZ -i fossify 2>/dev/null \
 | xargs -0 -r sed -i \
     -e 's/org\.fossify\./org.daystack./g' \
     -e 's/org\.fossify:commons/org.daystack:commons/g' \
     -e 's/libs\.fossify\.commons/libs.daystack.commons/g' \
     -e 's/^fossify-commons = /daystack-commons = /' \
     -e 's/^#Fossify/#daystack/' \
     -e 's/Fossify Phone/daystack Phone/g' \
     -e 's/FossifyApp/DaystackApp/g' \
     -e 's/FossifyThankYou/ThankYouApp/g' \
     -e 's/FossifyDonationPlatforms/DonationPlatforms/g' \
     -e 's/FossifyCryptoAddresses/CryptoAddresses/g' \
     -e 's/FossifyBroadcastReceiver/DaystackBroadcastReceiver/g' \
     -e 's/startsWith("org\.fossify")/startsWith("org.daystack")/g' \
     -e 's/fossify_commons/daystack_commons/g' \
     -e 's/donate_to_fossify/donate_to_daystack/g' \
     -e 's/more_fossify_apps/more_daystack_apps/g' \
     -e 's/all_fossify_apps/all_daystack_apps/g' \
     -e 's/requires_fossify_thank_you/requires_thank_you/g' \
     -e 's/settings_all_fossify_apps_label/settings_all_daystack_apps_label/g' \
     -e 's/Fossify Commons/daystack Commons/g' \
     -e 's/^group = "org.fossify"/group = "org.daystack"/' \
     -e 's/Fossify-Commons/daystack-commons/g' \
     -e 's/Copyright © Fossify/Copyright © daystack/g'
echo "Remaining Fossify mentions (review by hand):"
grep -rIin fossify . --exclude-dir=.git --exclude-dir=build --exclude-dir=.gradle --exclude-dir=tools --exclude='*.md' --exclude=lint-baseline.xml || true
