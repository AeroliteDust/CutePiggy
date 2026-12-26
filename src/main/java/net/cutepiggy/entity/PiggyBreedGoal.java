package net.cutepiggy.entity;

import net.minecraft.world.entity.ai.goal.BreedGoal;

/** Keeps vanilla partner selection, navigation, timing, and the baby-spawn event. */
final class PiggyBreedGoal extends BreedGoal {
    private int elapsed;

    PiggyBreedGoal(CutePiggyEntity pig) {
        super(pig, 1.0D);
    }

    @Override
    public void start() {
        super.start();
        elapsed = 0;
    }

    @Override
    public void tick() {
        if (partner == null || !animal.canMate(partner)) return;
        super.tick();
        // Vanilla breeds below 3 blocks center-to-center. Two 5x pigs at
        // contact are still 4.5 blocks apart, even on completely flat ground.
        if (++elapsed < adjustedTickDelay(60) || partner == null || !animal.canMate(partner)) return;
        if (animal.distanceToSqr(partner) < 9D) return;
        if (animal.getBoundingBox().distanceToSqr(partner.getBoundingBox()) < 1D
                && animal.hasLineOfSight(partner)) {
            breed();
        }
    }
}
