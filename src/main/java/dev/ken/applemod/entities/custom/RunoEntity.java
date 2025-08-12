package dev.ken.applemod.entities.custom;

import dev.ken.applemod.entities.animations.RunoModelAnimation;
import dev.ken.applemod.items.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("OverrideOnly")
public class RunoEntity extends PathfinderMob {
    public RunoEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }


    private static final EntityDataAccessor<Boolean> ATTACKING =
            SynchedEntityData.defineId(RunoEntity.class, EntityDataSerializers.BOOLEAN);

    public final AnimationState attackAnimation = new AnimationState();
    private int attackAnimationTimeout = 0;


    @Override
    protected void registerGoals() {
        // 戦闘/行動
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.8D, true)); // ← 攻撃は優先度を上げる(2)
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8D)); // ← 徘徊は低め(7)
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));

        // ターゲット
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));

        // 「見える＆到達できる」相手のみ。見失い記憶は短め
        NearestAttackableTargetGoal<Zombie> nearGoal =
                new NearestAttackableTargetGoal<>(this, Zombie.class, /*mustSee*/ true, /*mustReach*/ true);
        nearGoal.setUnseenMemoryTicks(40); // 2秒くらいで忘れる
        this.targetSelector.addGoal(2, nearGoal);
    }


    protected void updateWalkAnim(float pPartialTicks) {
        float f;
        if (this.getPose() == Pose.STANDING && !this.isSprinting()){
            f = Math.min(pPartialTicks * 6.0F, 1.0F);
        }else {
            f = 0.0F;
        }
        this.walkAnimation.update(f, 0.2F);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            setupAnimationStates();
        }
    }

    private void setupAnimationStates() {
        if (this.isAttacking() && this.attackAnimationTimeout <= 0) {
            attackAnimationTimeout = 15;
            attackAnimation.start(this.tickCount);
        }else {
            attackAnimationTimeout--;
        }

        if (!this.isAttacking()) {
            attackAnimation.stop();
        }
    }


    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ATTACKING, false);
    }

    public void setAttacking(boolean attacking) {
        this.entityData.set(ATTACKING, attacking);
    }
    public boolean isAttacking() {
        return this.entityData.get(ATTACKING);
    }



    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData entityData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(world, difficulty, reason, entityData, dataTag);

        if (this.random.nextFloat() < 0.5F) { // 10%の確率で
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.NOISE.get()));
        }

        return data;
    }


    @Override
    public MobType getMobType() {
        return super.getMobType();
    }
    @Override
    public boolean isPushable() {
        return true;
    }
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.isIndirect()) {
            return false;
        }
        return super.hurt(source, amount);
    }


    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.ARMOR_TOUGHNESS,1.0D)
                .add(Attributes.ATTACK_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PANDA_AGGRESSIVE_AMBIENT;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        return SoundEvents.PANDA_HURT;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PANDA_DEATH;
    }
}
