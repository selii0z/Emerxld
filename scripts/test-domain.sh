#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
base=src/main/java/fr/selii0z/emerxld
tests=src/test/java/fr/selii0z/emerxld
javac --release 21 -encoding UTF-8 -d "$out" \
  "$base"/progression/*.java \
  "$base"/storage/ProfileStore.java \
  "$base"/materials/{MaterialTier,DiscoveryChance}.java \
  "$base"/equipment/{EquipmentTier,SpecialtyEffects}.java \
  "$tests"/equipment/SpecialtyEffectsTest.java \
  "$base"/quality/QualityRoll.java \
  "$tests"/progression/*.java \
  "$tests"/storage/ProfileStoreSmokeTest.java \
  "$tests"/materials/DiscoverySmokeTest.java \
  "$tests"/quality/QualityRollSmokeTest.java
for test in storage.ProfileStoreSmokeTest storage.ProfileMigrationTest progression.SkillSmokeTest materials.DiscoverySmokeTest quality.QualityRollSmokeTest progression.CollectionSmokeTest progression.RewardSmokeTest progression.DomainVerification equipment.SpecialtyEffectsTest progression.SkillBonusesTest progression.AdvancedSkillsTest progression.AdvancedCraftSkillsTest progression.ArtisanSkillsTest; do
  java -cp "$out" "fr.selii0z.emerxld.$test"
  echo "PASS: $test"
done
