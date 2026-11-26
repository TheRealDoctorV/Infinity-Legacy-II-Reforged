package dk.reforged.mfm;

import com.leclowndu93150.thaumaturge.content.infusion.InfusionJobRecipe;
import java.util.UUID;

/** A commissioned controller starts the real native job; it never produces its result. */
public interface MatrixAutomationBridge {
    boolean reforgedMfm$startCommissionedJob(InfusionJobRecipe recipe, UUID owner);
}
