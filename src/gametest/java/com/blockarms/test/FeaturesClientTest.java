package com.blockarms.test;

import java.util.ArrayList;
import java.util.List;

import com.blockarms.GunItem;
import com.blockarms.ModEffects;
import com.blockarms.ModItems;
import com.blockarms.gear.Gear;
import com.blockarms.mob.ModMobs;
import com.blockarms.radio.Radio;
import com.blockarms.wall.BarrierEntity;
import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import net.minecraft.client.CameraType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;

/** Walks through the guns, gear, gadgets and mobs, taking pictures and checking each one works. */
@SuppressWarnings("UnstableApiUsage")
public class FeaturesClientTest implements FabricClientGameTest {
	private final List<String> failures = new ArrayList<>();
	private ClientGameTestContext context;
	private TestServerContext server;

	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;

		try (TestSingleplayerContext game = context.worldBuilder().create()) {
			game.getConnection().waitForChunksRender();
			this.server = game.getServer();
			run("difficulty normal");
			run("time set noon");
			run("gamerule doMobSpawning false");
			run("gamemode survival @a");
			run("effect give @a minecraft:resistance infinite 4 true");
			face(0, 5);
			context.waitTicks(20);

			guns();
			reloads();
			holding();
			gear();
			gadgets();
			mobs();
			recipes();
			strappedGear();
			explosives();
		}

		if (!this.failures.isEmpty()) {
			throw new AssertionError("FEATURE checks failed: " + String.join(" | ", this.failures));
		}
	}

	private void run(String command) {
		this.server.runCommand(command);
	}

	private void face(float yaw, float pitch) {
		run("execute as @a at @s run tp @s ~ ~ ~ " + yaw + " " + pitch);
	}

	private void shot(String name) {
		this.context.takeScreenshot(name);
	}

	private void check(boolean ok, String what) {
		if (!ok) {
			this.failures.add(what);
			System.out.println("FEATURE failed: " + what);
		}
	}

	private void hold(String item) {
		run("item replace entity @a weapon.mainhand with " + item);
		this.context.waitTicks(14);
	}

	private void clear() {
		run("kill @e[type=!minecraft:player]");
		run("clear @a");
		this.context.waitTicks(25);
		run("kill @e[type=minecraft:item]");
		run("kill @e[type=minecraft:experience_orb]");
		this.context.waitTicks(2);
	}

	private static ServerPlayer player(MinecraftServer s) {
		return s.getPlayerList().getPlayers().get(0);
	}

	private static List<Mob> near(MinecraftServer s) {
		ServerPlayer player = player(s);
		return ((ServerLevel) player.level()).getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(32.0), Mob::isAlive);
	}

	private static int walls(MinecraftServer s) {
		ServerPlayer player = player(s);
		return ((ServerLevel) player.level()).getEntitiesOfClass(BarrierEntity.class, player.getBoundingBox().inflate(16.0)).size();
	}

	private void use() {
		this.context.getInput().holdKey(options -> options.keyUse);
		this.context.waitTicks(2);
		this.context.getInput().releaseKey(options -> options.keyUse);
		this.context.waitTicks(10);
	}

	private void tap() {
		this.context.getInput().holdKey(options -> options.keyAttack);
		this.context.waitTicks(2);
		this.context.getInput().releaseKey(options -> options.keyAttack);
	}

	/** A first-person picture of every gun, and a few through the sights. */
	private void guns() {
		List<String> names = new ArrayList<>();

		for (Item item : BuiltInRegistries.ITEM) {
			if (item instanceof GunItem gun) {
				names.add(gun.gunName());
			}
		}

		check(names.size() >= 29, "only " + names.size() + " guns registered");

		for (String name : names) {
			hold("blockarms:" + name + "[blockarms:loaded=5]");
			shot("gun-" + name);
		}

		for (String name : new String[] {"glock17", "colt_python", "awm", "m16", "spas12"}) {
			hold("blockarms:" + name + "[blockarms:loaded=5]");
			this.context.getInput().holdKey(options -> options.keyUse);
			this.context.waitTicks(12);
			shot("aim-" + name);
			this.context.getInput().releaseKey(options -> options.keyUse);
			this.context.waitTicks(6);
		}

		// The instant of firing.
		for (String name : new String[] {"desert_eagle", "remington_870"}) {
			hold("blockarms:" + name + "[blockarms:loaded=5]");
			this.context.getInput().holdKey(options -> options.keyAttack);
			this.context.waitTicks(1);
			shot("fire-" + name);
			this.context.getInput().releaseKey(options -> options.keyAttack);
			this.context.waitTicks(20);
		}

		face(0, 5);
	}

	/** Three moments from each kind of reload, loading out of a Bullet Holder. */
	private void reloads() {
		clear();
		run("item replace entity @a weapon.offhand with blockarms:bullet_holder[minecraft:container=["
				+ "{slot:0,item:{id:\"blockarms:rifle_rounds\",count:64}},{slot:1,item:{id:\"blockarms:small_rounds\",count:64}},"
				+ "{slot:2,item:{id:\"blockarms:heavy_rounds\",count:64}},{slot:3,item:{id:\"blockarms:shotgun_shells\",count:64}},"
				+ "{slot:4,item:{id:\"blockarms:rifle_rounds\",count:64}},{slot:5,item:{id:\"blockarms:rifle_rounds\",count:64}},"
				+ "{slot:6,item:{id:\"blockarms:small_rounds\",count:64}},{slot:7,item:{id:\"blockarms:small_rounds\",count:64}}]]");

		for (String name : new String[] {"ak47", "glock17", "p90", "m249_saw", "remington_870", "winchester_1894", "mosin_nagant", "colt_python"}) {
			Item item = BuiltInRegistries.ITEM.stream()
					.filter(i -> i instanceof GunItem gun && gun.gunName().equals(name)).findFirst().orElse(null);

			if (item == null) {
				check(false, "no gun called " + name);
				continue;
			}

			int ticks = ((GunItem) item).spec().reload();
			hold("blockarms:" + name + "[blockarms:loaded=0]");
			tap();
			int done = 0;

			for (float at : new float[] {0.3F, 0.55F, 0.83F}) {
				int until = (int) (ticks * at);
				this.context.waitTicks(Math.max(1, until - done));
				done = Math.max(done + 1, until);
				shot("reload-" + name + "-" + (int) (at * 100));
			}

			this.context.waitTicks(ticks - done + 10);
			int loaded = this.server.computeOnServer(s -> GunItem.loaded(player(s).getMainHandItem()));
			check(loaded == ((GunItem) item).spec().magazine(), name + " reloaded from holder to " + loaded);
		}

		// The holder's own screen.
		run("item replace entity @a weapon.offhand with minecraft:air");
		hold("blockarms:bullet_holder[minecraft:container=[{slot:0,item:{id:\"blockarms:rifle_rounds\",count:64}},"
				+ "{slot:5,item:{id:\"blockarms:small_rounds\",count:30}}]]");
		use();
		shot("bullet-holder");
		this.context.getInput().pressKey(InputConstants.KEY_ESCAPE);
		this.context.waitTicks(10);
	}

	/** How holding a gun looks to other people. */
	private void holding() {
		clear();
		face(0, 5);
		hold("blockarms:ak47[blockarms:loaded=30]");
		this.context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
		this.context.waitTicks(20);
		shot("third-person-front");
		this.context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
		this.context.waitTicks(10);
		shot("third-person-back");
		this.context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
	}

	private void gear() {
		clear();
		face(0, 0);
		run("item replace entity @a armor.chest with minecraft:iron_chestplate");
		run("item replace entity @a armor.head with blockarms:scramble_helmet");
		this.context.waitTicks(10);
		int before = this.server.computeOnServer(s -> player(s).getArmorValue());
		hold("blockarms:plate_carrier");
		use();
		int after = this.server.computeOnServer(s -> player(s).getArmorValue());
		check(after == before + 5, "vest on chestplate changed armour " + before + " to " + after);
		hold("blockarms:night_vision_goggles");
		use();
		boolean attached = this.server.computeOnServer(s -> Gear.has(player(s).getItemBySlot(EquipmentSlot.HEAD), ModItems.NIGHT_VISION_GOGGLES));
		check(attached, "goggles did not clip onto the helmet");
		this.context.waitTicks(20);
		check(this.server.computeOnServer(s -> player(s).hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION)), "no night vision");

		run("item replace entity @a weapon.mainhand with minecraft:air");
		run("item replace entity @a armor.legs with blockarms:combat_pants");
		run("item replace entity @a armor.feet with blockarms:combat_boots");
		this.context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
		this.context.waitTicks(20);
		shot("gear-attached");

		int dressed = this.server.computeOnServer(s -> player(s).getArmorValue());
		this.context.getInput().pressKey(InputConstants.KEY_H);
		this.context.waitTicks(10);
		int stripped = this.server.computeOnServer(s -> player(s).getArmorValue());
		check(stripped == dressed - 5, "taking the vest off changed armour " + dressed + " to " + stripped);
		check(this.server.computeOnServer(s -> player(s).getInventory().countItem(ModItems.PLATE_CARRIER)) == 1, "vest not returned");

		run("item replace entity @a armor.head with blockarms:ballistic_helmet");
		run("item replace entity @a armor.chest with blockarms:plate_carrier");
		hold("blockarms:gas_mask");
		use();
		this.context.waitTicks(10);
		shot("gear-standalone");
		this.context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
		this.context.waitTicks(10);
		shot("gear-back");
		this.context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));

		// A first aid kit stops the bleeding.
		run("effect give @a blockarms:bleeding 60");
		hold("blockarms:medkit 2");
		this.context.getInput().holdKey(options -> options.keyUse);
		this.context.waitTicks(60);
		this.context.getInput().releaseKey(options -> options.keyUse);
		this.context.waitTicks(5);
		check(!this.server.computeOnServer(s -> player(s).hasEffect(ModEffects.BLEEDING)), "medkit left the player bleeding");
	}

	private void gadgets() {
		clear();
		face(0, 5);
		hold("blockarms:wall_deployer");
		use();
		check(this.server.computeOnServer(FeaturesClientTest::walls) == 1, "wall was not placed");
		check(this.server.computeOnServer(s -> player(s).getMainHandItem().isEmpty()), "wall item was not used up");
		this.context.waitTicks(20);
		shot("wall");
		face(25, 5);
		this.context.waitTicks(10);
		shot("wall-side");
		face(0, 5);
		hold("blockarms:ak47[blockarms:loaded=30]");
		this.context.getInput().holdKey(options -> options.keyAttack);
		this.context.waitTicks(20);
		this.context.getInput().releaseKey(options -> options.keyAttack);
		this.context.waitTicks(10);
		check(this.server.computeOnServer(FeaturesClientTest::walls) == 1, "bullets destroyed the wall");

		clear();
		hold("blockarms:walkie_talkie");
		use();
		this.context.getInput().typeChars("Alpha to base");
		this.context.getInput().pressKey(InputConstants.KEY_RETURN);
		this.context.waitTicks(15);
		this.context.getInput().pressKey(InputConstants.KEY_TAB);
		this.context.getInput().typeChars("fox7");
		this.context.getInput().pressKey(InputConstants.KEY_RETURN);
		this.context.waitTicks(15);
		String channel = this.server.computeOnServer(s -> Radio.channel(player(s).getMainHandItem()));
		check(channel.equals("FOX7"), "radio channel is " + channel);
		this.context.getInput().typeChars("Anyone on this channel? Over.");
		this.context.getInput().pressKey(InputConstants.KEY_RETURN);
		this.context.waitTicks(15);
		shot("radio-panel");
		this.context.getInput().pressKey(InputConstants.KEY_ESCAPE);
		this.context.waitTicks(10);
		shot("radio-hud");
	}

	private void mobs() {
		clear();
		face(0, 8);
		run("item replace entity @a armor.head with blockarms:scramble_helmet");

		// A line-up, one of each.
		String[] kinds = {"thug", "raider", "mercenary", "juggernaut", "bodyguard"};

		for (int i = 0; i < kinds.length; i++) {
			run("execute at @p run summon blockarms:" + kinds[i] + " " + String.format("~%.1f ~ ~7", 4.0 - i * 2.0));
		}

		this.server.runOnServer(s -> near(s).forEach(mob -> {
			mob.setNoAi(true);
			mob.snapTo(mob.getX(), mob.getY(), mob.getZ(), 180.0F, 0.0F);
			mob.yBodyRot = 180.0F;
			mob.yHeadRot = 180.0F;
		}));
		this.context.waitTicks(30);
		shot("mobs-lineup");
		long armed = this.server.computeOnServer(s -> near(s).stream().filter(mob -> mob.getMainHandItem().getItem() instanceof GunItem).count());
		check(armed == 5, "only " + armed + " of 5 mobs have guns");

		// Helmet bar: some in view, some off to the sides.
		run("kill @e[type=!minecraft:player]");
		this.context.waitTicks(30);
		run("execute at @p run summon blockarms:thug ~-3 ~ ~8");
		run("execute at @p run summon blockarms:mercenary ~9 ~ ~1");
		run("execute at @p run summon blockarms:raider ~-7 ~ ~-4");
		this.server.runOnServer(s -> near(s).forEach(mob -> mob.setNoAi(true)));
		this.context.waitTicks(10);
		this.server.runOnServer(s -> near(s).forEach(mob -> mob.setTarget(player(s))));
		this.context.waitTicks(20);
		shot("helmet-bar");
		clear();

		// An enemy must actually open fire and hurt.
		run("effect clear @a minecraft:resistance");
		run("attribute @p minecraft:max_health base set 400");
		run("effect give @a minecraft:instant_health 1 8");
		face(0, 5);
		this.context.waitTicks(20);
		float full = this.server.computeOnServer(s -> player(s).getHealth());
		run("execute at @p run summon blockarms:mercenary ~ ~ ~14");
		this.context.waitTicks(30);
		shot("mercenary-firing");
		this.context.waitTicks(100);
		float left = this.server.computeOnServer(s -> player(s).getHealth());
		check(left < full, "mercenary never hit the player (" + full + " to " + left + ")");
		run("kill @e[type=!minecraft:player]");
		run("effect give @a minecraft:resistance infinite 4 true");
		this.context.waitTicks(30);

		// Juggernaut: boss bar.
		run("execute at @p run summon blockarms:juggernaut ~ ~ ~9");
		this.context.waitTicks(40);
		shot("juggernaut");
		run("kill @e[type=!minecraft:player]");
		this.context.waitTicks(30);

		// The bodyguard must fight for the player and never hurt them.
		run("effect clear @a minecraft:resistance");
		run("execute at @p run summon blockarms:bodyguard ~2 ~ ~1");
		this.context.waitTicks(10);
		run("execute at @p run summon blockarms:thug ~-2 ~ ~12");
		this.context.waitTicks(200);
		boolean thugDown = this.server.computeOnServer(s -> near(s).stream()
				.noneMatch(mob -> mob.getType() == ModMobs.THUG && !mob.hasEffect(ModEffects.KNOCKED_OUT)));
		check(thugDown, "bodyguard did not take down the thug");
		boolean guardAlive = this.server.computeOnServer(s -> near(s).stream().anyMatch(mob -> mob.getType() == ModMobs.BODYGUARD));
		check(guardAlive, "bodyguard died to a thug");
		face(-60, 10);
		this.context.waitTicks(10);
		shot("bodyguard");
		run("effect give @a minecraft:resistance infinite 4 true");
		clear();

		// A warden takes head shots like anything else.
		face(0, 5);
		run("execute at @p run summon minecraft:warden ~ ~ ~6 {NoAI:1b,Rotation:[180f,0f]}");
		hold("blockarms:barrett_m82[blockarms:loaded=5]");
		float[] health = {0};
		this.server.runOnServer(s -> {
			Mob warden = near(s).get(0);
			warden.yBodyRot = 180.0F;
			health[0] = warden.getHealth();
			ServerPlayer player = player(s);
			double up = warden.getY() + warden.getBbHeight() * 0.86 - player.getEyeY();
			player.connection.teleport(player.getX(), player.getY(), player.getZ(), 0.0F,
					(float) -Math.toDegrees(Math.atan2(up, warden.getZ() - player.getZ())));
		});
		this.context.waitTicks(20);
		shot("warden");
		tap();
		this.context.waitTicks(10);
		boolean felled = this.server.computeOnServer(s -> near(s).stream().allMatch(mob -> mob.hasEffect(ModEffects.KNOCKED_OUT)));
		check(felled, "head shot did not fell the warden (health was " + health[0] + ")");
		run("kill @e[type=!minecraft:player]");
		robbery();
		play();
		endless();
		defenses();
	}

	/** Pointing a gun at a villager empties their pockets, once, and changes their look. */
	private void robbery() {
		clear();
		face(0, 12);
		run("execute at @p run summon minecraft:villager ~ ~ ~4 {NoAI:1b,Rotation:[180f,0f],VillagerData:{profession:\"minecraft:farmer\",type:\"minecraft:plains\",level:1}}");
		this.context.waitTicks(20);
		shot("villager-before");
		hold("blockarms:glock17[blockarms:loaded=5]");
		this.context.waitTicks(25);
		shot("villager-robbed");
		this.context.waitTicks(40);
		int emeralds = this.server.computeOnServer(s -> player(s).getInventory().countItem(net.minecraft.world.item.Items.EMERALD)
				+ loose(s, net.minecraft.world.item.Items.EMERALD));
		int diamonds = this.server.computeOnServer(s -> player(s).getInventory().countItem(net.minecraft.world.item.Items.DIAMOND)
				+ loose(s, net.minecraft.world.item.Items.DIAMOND));
		check(emeralds >= 2 && emeralds <= 5, "robbery gave " + emeralds + " emeralds");
		check(diamonds >= 1 && diamonds <= 2, "robbery gave " + diamonds + " diamonds");
		run("kill @e[type=!minecraft:player]");
	}

	/** The practice target scores a shot, and a whole mission can be won. */
	private void play() {
		clear();
		face(0, 0);
		hold("blockarms:practice_target");
		use();
		int targets = this.server.computeOnServer(s -> targets(s).size());
		check(targets == 1, "practice target was not set up");
		hold("blockarms:glock17[blockarms:loaded=5]");
		this.server.runOnServer(s -> {
			ServerPlayer player = player(s);
			var target = targets(s).get(0);
			double up = target.getY() + com.blockarms.play.TargetEntity.CENTRE - player.getEyeY();
			double dx = target.getX() - player.getX();
			double dz = target.getZ() - player.getZ();
			player.connection.teleport(player.getX(), player.getY(), player.getZ(), (float) Math.toDegrees(Math.atan2(-dx, dz)),
					(float) -Math.toDegrees(Math.atan2(up, Math.hypot(dx, dz))));
		});
		this.context.getInput().holdKey(options -> options.keyUse);
		this.context.waitTicks(20);
		tap();
		this.context.waitTicks(3);
		shot("target-hit");
		this.context.getInput().releaseKey(options -> options.keyUse);
		this.context.waitTicks(20);
		int score = this.server.computeOnServer(s -> targets(s).get(0).total());
		check(score >= 8, "a centred shot scored " + score);
		check(goal("root") && (score < 10 || goal("bullseye")), "shooting goals not awarded");
		run("kill @e[type=!minecraft:player]");

		clear();
		face(0, 10);
		run("effect give @a minecraft:resistance infinite 4 true");
		hold("blockarms:mission_flare");
		use();
		this.context.waitTicks(80);
		shot("mission");

		for (int wave = 1; wave <= 5; wave++) {
			int enemies = this.server.computeOnServer(s -> near(s).size());
			check(enemies >= 2, "wave " + wave + " had " + enemies + " enemies");
			run("kill @e[type=!minecraft:player]");
			this.context.waitTicks(150);
		}

		check(goal("mission"), "mission was not completed");
		check(this.server.computeOnServer(s -> player(s).getInventory().countItem(net.minecraft.world.item.Items.DIAMOND)) >= 6, "no mission reward");
		run("advancement grant @a until blockarms:juggernaut");
		this.context.getInput().pressKey(options -> options.keyAdvancements);
		this.context.waitTicks(20);
		shot("goals");
		this.context.getInput().pressKey(InputConstants.KEY_ESCAPE);
		this.context.waitTicks(10);
	}

	private boolean goal(String name) {
		return this.server.computeOnServer(s -> player(s).getAdvancements()
				.getOrStartProgress(s.getAdvancements().get(com.blockarms.BlockArms.id(name))).isDone());
	}

	private static List<com.blockarms.play.TargetEntity> targets(MinecraftServer s) {
		ServerPlayer player = player(s);
		return ((ServerLevel) player.level()).getEntitiesOfClass(com.blockarms.play.TargetEntity.class, player.getBoundingBox().inflate(16.0));
	}

	/** The Eclipse keeps firing without ever running out. */
	private void endless() {
		clear();
		face(0, 5);
		hold("blockarms:eclipse");
		shot("eclipse");
		this.context.getInput().holdKey(options -> options.keyUse);
		this.context.waitTicks(15);
		shot("eclipse-aim");
		this.context.getInput().releaseKey(options -> options.keyUse);
		this.context.waitTicks(10);
		this.context.getInput().holdKey(options -> options.keyAttack);
		this.context.waitTicks(30);
		shot("eclipse-firing");
		int flying = this.server.computeOnServer(s -> ((ServerLevel) player(s).level())
				.getEntitiesOfClass(com.blockarms.BulletEntity.class, player(s).getBoundingBox().inflate(128.0)).size());
		this.context.getInput().releaseKey(options -> options.keyAttack);
		check(flying >= 5, "eclipse only had " + flying + " bullets in the air");
		int loaded = this.server.computeOnServer(s -> GunItem.loaded(player(s).getMainHandItem()));
		check(loaded == 100, "eclipse used up rounds: " + loaded);
	}

	/** Each turret shoots, an enemy turret hunts the player, and the cannon only breaks a few blocks. */
	private void defenses() {
		for (String name : new String[] {"sentry", "gatling", "siege"}) {
			clear();
			face(0, 10);
			run("gamemode creative @a");
			hold("blockarms:" + name + "_turret");
			use();
			run("execute at @p run summon minecraft:husk ~2 ~ ~8 {NoAI:1b,Tags:[\"mark\"],Health:20f,PersistenceRequired:1b}");
			this.context.waitTicks(100);
			shot("turret-" + name);
			float left = this.server.computeOnServer(s -> {
				ServerPlayer player = player(s);
				return ((ServerLevel) player.level()).getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
						player.getBoundingBox().inflate(20.0), e -> e.entityTags().contains("mark")).stream()
						.map(net.minecraft.world.entity.LivingEntity::getHealth).findFirst().orElse(0F);
			});
			check(left < 20, name + " turret did not hurt the husk");
			run("kill @e[type=!minecraft:player]");
		}

		clear();
		face(0, 5);
		run("gamemode creative @a");
		this.context.getInput().holdKey(options -> options.keyShift);
		this.context.waitTicks(5);
		hold("blockarms:sentry_turret");
		use();
		this.context.getInput().releaseKey(options -> options.keyShift);
		run("gamemode survival @a");
		this.context.waitTicks(80);
		shot("turret-enemy");
		float health = this.server.computeOnServer(s -> player(s).getHealth());
		float full = this.server.computeOnServer(s -> player(s).getMaxHealth());
		check(health < full, "enemy turret did not shoot the player");
		run("gamemode creative @a");
		run("kill @e[type=!minecraft:player]");

		clear();
		face(0, 0);
		hold("blockarms:cannon");
		use();
		run("execute at @p run fill ~-3 ~ ~10 ~3 ~4 ~10 minecraft:stone");
		run("execute at @p run summon minecraft:husk ~2.5 ~ ~9 {NoAI:1b,Tags:[\"beside\"],PersistenceRequired:1b}");
		this.context.waitTicks(10);
		shot("cannon");
		this.server.runOnServer(s -> {
			ServerPlayer player = player(s);
			var cannon = ((ServerLevel) player.level()).getEntitiesOfClass(com.blockarms.defense.CannonEntity.class,
					player.getBoundingBox().inflate(8.0)).get(0);
			cannon.interact(player, net.minecraft.world.InteractionHand.MAIN_HAND, cannon.position());
		});
		this.context.waitTicks(30);
		shot("cannon-fired");
		int broken = this.server.computeOnServer(s -> {
			ServerPlayer player = player(s);
			var base = player.blockPosition();
			int holes = 0;

			for (int x = -3; x <= 3; x++) {
				for (int y = 0; y <= 4; y++) {
					if (player.level().getBlockState(base.offset(x, y, 10)).isAir()) {
						holes++;
					}
				}
			}

			return holes;
		});
		check(broken >= 1 && broken <= 5, "cannonball broke " + broken + " blocks");
		run("execute at @p run fill ~-3 ~ ~10 ~3 ~4 ~10 minecraft:air");
		run("kill @e[type=!minecraft:player]");
		warlord();
	}

	private <T> T boss(java.util.function.Function<com.blockarms.mob.WarlordMob, T> ask, T none) {
		return this.server.computeOnServer(s -> {
			var found = ((ServerLevel) player(s).level()).getEntities(ModMobs.WARLORD, net.minecraft.world.entity.LivingEntity::isAlive);
			return found.isEmpty() ? none : ask.apply(found.get(0));
		});
	}

	private float bossHealth() {
		return boss(net.minecraft.world.entity.LivingEntity::getHealth, -1.0F);
	}

	/** A hit from the player far bigger than any gun. */
	private void smite() {
		boss(b -> {
			ServerLevel level = (ServerLevel) b.level();
			var bullet = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE)
					.get(com.blockarms.BlockArms.id("bullet")).orElseThrow();
			ServerPlayer player = player(level.getServer());
			b.hurtServer(level, new net.minecraft.world.damagesource.DamageSource(bullet, player, player), 10000.0F);
			return true;
		}, false);
	}

	private int helpers() {
		return this.server.computeOnServer(s -> ((ServerLevel) player(s).level())
				.getEntitiesOfClass(com.blockarms.mob.SoldierMob.class, player(s).getBoundingBox().inflate(64.0),
						mob -> mob.isAlive() && mob.entityTags().contains(com.blockarms.mob.WarlordMob.MINION_TAG)).size());
	}

	/** Wears the boss down to the end of the phase, then checks the shield and clears his guards. */
	private void breakPhase(int next) {
		float floor = next == 2 ? 2000.0F / 3 : 1000.0F / 3;
		boss(b -> {
			b.setHealth(floor + 8);
			return true;
		}, false);
		smite();
		this.context.waitTicks(40);
		check(boss(b -> b.phase() == next && b.shielded(), false), "no shield at the start of phase " + next);
		check(Math.abs(bossHealth() - floor) < 1.0F, "health went past the phase " + next + " line: " + bossHealth());
		check(helpers() >= 3, "no guards in phase " + next + ": " + helpers());
		smite();
		check(Math.abs(bossHealth() - floor) < 1.0F, "shielded warlord was hurt");
		shot("warlord-shield-" + next);
		run("kill @e[tag=blockarms_minion]");
		this.context.waitTicks(30);
		check(boss(b -> !b.shielded(), false), "shield stayed up after the guards died, phase " + next);
		smite();
		check(bossHealth() < floor - 1, "warlord could not be hurt after the shield, phase " + next);
	}

	private void warlord() {
		clear();
		run("gamemode creative @a");
		face(0, -8);
		hold("blockarms:warlord_flare");
		use();
		this.context.waitTicks(20);
		shot("warlord-arrives");
		check(bossHealth() == 1000.0F, "warlord health on arrival: " + bossHealth());
		smite();
		check(bossHealth() == 1000.0F, "warlord was hurt while arriving");
		use();
		int bosses = this.server.computeOnServer(s -> ((ServerLevel) player(s).level())
				.getEntities(ModMobs.WARLORD, net.minecraft.world.entity.LivingEntity::isAlive).size());
		check(bosses == 1, "a second warlord could be called: " + bosses);
		this.context.waitTicks(60);
		shot("warlord");

		// One enormous hit only takes a little.
		smite();
		check(bossHealth() >= 1000.0F - com.blockarms.mob.WarlordMob.MOST_PER_HIT - 0.5F && bossHealth() < 1000.0F,
				"one hit left the warlord on " + bossHealth());

		// Left alone, he recovers.
		boss(b -> {
			b.setHealth(700);
			return true;
		}, false);
		this.context.waitTicks(330);
		check(bossHealth() == 1000.0F, "warlord did not recover when left alone: " + bossHealth());

		// The fight itself. The player cannot die here, so it can be watched.
		run("gamemode survival @a");
		run("effect give @a minecraft:resistance infinite 4 true");
		face(0, -8);
		this.context.waitTicks(150);
		shot("warlord-fight");
		check(helpers() >= 1, "warlord summoned nobody");
		face(0, -8);
		this.context.waitTicks(60);
		shot("warlord-fight-2");

		breakPhase(2);
		face(0, -8);
		this.context.waitTicks(80);
		shot("warlord-phase-2");
		breakPhase(3);
		face(0, -8);
		this.context.waitTicks(90);
		shot("warlord-rage");

		run("gamemode creative @a");
		run("kill @e[type=blockarms:warlord]");
		this.context.waitTicks(30);
		shot("warlord-dead");
		check(bossHealth() < 0, "warlord survived /kill");
		check(helpers() == 0, "helpers outlived the warlord: " + helpers());
		int prize = this.server.computeOnServer(s -> ((ServerLevel) player(s).level())
				.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, player(s).getBoundingBox().inflate(64.0))
				.stream().filter(drop -> drop.getItem().getItem() == ModItems.ECLIPSE).mapToInt(drop -> 1).sum());
		int held = this.server.computeOnServer(s -> player(s).getInventory().countItem(ModItems.ECLIPSE));
		check(prize + held >= 1, "warlord did not drop the Eclipse");
		run("kill @e[type=!minecraft:player]");
		run("effect clear @a");
	}

	/** Every recipe, laid out in a crafting grid, makes its item and nothing else; and the player knows it. */
	private void recipes() {
		List<String> problems = this.server.computeOnServer(s -> {
			List<String> bad = new ArrayList<>();
			ServerPlayer player = player(s);
			int checked = 0;

			for (Item item : BuiltInRegistries.ITEM) {
				var id = BuiltInRegistries.ITEM.getKey(item);
				String name = id.getPath();
				boolean unfriendly = name.endsWith("_spawn_egg") && !name.startsWith("bodyguard");

				// The bullet is only what a shot looks like in the air, not something to own.
				if (!id.getNamespace().equals("blockarms") || unfriendly || name.equals("bullet")) {
					continue;
				}

				try (var stream = FeaturesClientTest.class.getResourceAsStream("/data/blockarms/recipe/" + name + ".json")) {
					if (stream == null) {
						bad.add(name + " has no recipe");
						continue;
					}

					var json = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(stream)).getAsJsonObject();
					var pattern = json.getAsJsonArray("pattern");
					var key = json.getAsJsonObject("key");
					int width = pattern.get(0).getAsString().length();
					List<net.minecraft.world.item.ItemStack> grid = new ArrayList<>();

					for (var row : pattern) {
						for (char c : row.getAsString().toCharArray()) {
							if (c == ' ') {
								grid.add(net.minecraft.world.item.ItemStack.EMPTY);
								continue;
							}

							String want = key.get(String.valueOf(c)).getAsString();
							want = want.equals("#minecraft:planks") ? "minecraft:oak_planks"
									: want.equals("#minecraft:wool") ? "minecraft:white_wool" : want;
							grid.add(new net.minecraft.world.item.ItemStack(
									BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse(want))));
						}
					}

					var input = net.minecraft.world.item.crafting.CraftingInput.of(width, pattern.size(), grid);
					List<String> made = s.getRecipeManager().getRecipes().stream()
							.filter(holder -> holder.value() instanceof net.minecraft.world.item.crafting.CraftingRecipe crafting
									&& crafting.matches(input, player.level()))
							.map(holder -> holder.id().identifier().toString())
							.toList();

					// A result bigger than one stack cannot be crafted at all.
					var result = json.getAsJsonObject("result");

					if (result.get("count").getAsInt() > new net.minecraft.world.item.ItemStack(item).getMaxStackSize()) {
						bad.add(name + " makes more than fits in a stack");
					}

					if (!made.equals(List.of("blockarms:" + name))) {
						bad.add(name + " grid makes " + made);
					}

					var holder = s.getRecipeManager().getRecipes().stream()
							.filter(r -> r.id().identifier().toString().equals("blockarms:" + name)).findFirst();

					if (holder.isEmpty() || !player.getRecipeBook().contains(holder.get().id())) {
						bad.add(name + " is not in the recipe book");
					}

					checked++;
				} catch (java.io.IOException e) {
					bad.add(name + ": " + e);
				}
			}

			System.out.println("Checked " + checked + " recipes");

			if (checked < 59) {
				bad.add("only " + checked + " recipes were checked");
			}

			return bad;
		});
		check(problems.isEmpty(), "recipes: " + String.join(", ", problems));
	}

	/** Every piece of military gear goes on top of a full set of netherite armour. */
	private void strappedGear() {
		clear();
		run("gamemode survival @a");
		face(0, 0);
		run("item replace entity @a armor.head with minecraft:netherite_helmet");
		run("item replace entity @a armor.chest with minecraft:netherite_chestplate");
		run("item replace entity @a armor.legs with minecraft:netherite_leggings");
		run("item replace entity @a armor.feet with minecraft:netherite_boots");
		this.context.waitTicks(10);
		int before = this.server.computeOnServer(s -> player(s).getArmorValue());
		double tough = this.server.computeOnServer(s -> player(s).getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS));

		for (String piece : new String[] {"ballistic_helmet", "night_vision_goggles", "gas_mask", "scramble_helmet",
				"plate_carrier", "combat_pants", "combat_boots"}) {
			hold("blockarms:" + piece);
			use();
		}

		List<String> missing = this.server.computeOnServer(s -> {
			List<String> lost = new ArrayList<>();
			ServerPlayer player = player(s);
			Item[] pieces = {ModItems.BALLISTIC_HELMET, ModItems.NIGHT_VISION_GOGGLES, ModItems.GAS_MASK, ModItems.SCRAMBLE_HELMET,
					ModItems.PLATE_CARRIER, ModItems.COMBAT_PANTS, ModItems.COMBAT_BOOTS};
			EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.HEAD, EquipmentSlot.HEAD, EquipmentSlot.HEAD,
					EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

			for (int i = 0; i < pieces.length; i++) {
				if (!Gear.has(player.getItemBySlot(slots[i]), pieces[i])) {
					lost.add(BuiltInRegistries.ITEM.getKey(pieces[i]).getPath());
				}
			}

			for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
				if (!BuiltInRegistries.ITEM.getKey(player.getItemBySlot(slot).getItem()).getPath().startsWith("netherite_")) {
					lost.add("netherite in " + slot);
				}
			}

			return lost;
		});
		check(missing.isEmpty(), "not worn over netherite: " + missing);
		check(this.server.computeOnServer(s -> player(s).getArmorValue()) >= before, "strapping gear on lowered armour");
		check(this.server.computeOnServer(s -> player(s).getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS))
				> tough, "strapped gear added no protection");
		check(this.server.computeOnServer(s -> !net.minecraft.world.entity.LivingEntity.PLAYER_NOT_WEARING_DISGUISE_ITEM.test(player(s))),
				"Endermen see through a SCRAMBLE helmet strapped onto netherite");
		// Goggles up, so the pictures are in normal light.
		this.context.getInput().pressKey(InputConstants.KEY_N);
		this.context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
		this.context.waitTicks(30);
		shot("over-netherite-front");
		this.context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
		this.context.waitTicks(10);
		shot("over-netherite-back");
		this.context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));

		// H gives every piece back and leaves the netherite as it was.
		this.context.getInput().pressKey(InputConstants.KEY_H);
		this.context.waitTicks(10);
		check(this.server.computeOnServer(s -> player(s).getArmorValue()) == before, "armour changed after taking the gear off");

		for (Item piece : new Item[] {ModItems.BALLISTIC_HELMET, ModItems.NIGHT_VISION_GOGGLES, ModItems.GAS_MASK, ModItems.SCRAMBLE_HELMET,
				ModItems.PLATE_CARRIER, ModItems.COMBAT_PANTS, ModItems.COMBAT_BOOTS}) {
			check(this.server.computeOnServer(s -> player(s).getInventory().countItem(piece)) == 1,
					"not given back: " + BuiltInRegistries.ITEM.getKey(piece).getPath());
		}

		// A military helmet that already carries goggles moves onto netherite with both.
		run("clear @a");
		run("item replace entity @a armor.head with blockarms:ballistic_helmet");
		hold("blockarms:night_vision_goggles");
		use();
		this.server.runOnServer(s -> {
			ServerPlayer player = player(s);
			player.setItemSlot(EquipmentSlot.MAINHAND, player.getItemBySlot(EquipmentSlot.HEAD).copy());
			player.setItemSlot(EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));
		});
		this.context.waitTicks(14);
		use();
		check(this.server.computeOnServer(s -> {
			var head = player(s).getItemBySlot(EquipmentSlot.HEAD);
			return head.getItem() == net.minecraft.world.item.Items.NETHERITE_HELMET && Gear.has(head, ModItems.BALLISTIC_HELMET)
					&& Gear.has(head, ModItems.NIGHT_VISION_GOGGLES);
		}), "helmet with goggles did not move onto netherite");
		run("clear @a");
	}

	private int count(Class<? extends net.minecraft.world.entity.Entity> kind) {
		return this.server.computeOnServer(s -> ((ServerLevel) player(s).level())
				.getEntitiesOfClass(kind, player(s).getBoundingBox().inflate(32.0), net.minecraft.world.entity.Entity::isAlive).size());
	}

	private void explosives() {
		// Grenade: lands among husks, hurts them, breaks nothing.
		clear();
		run("gamemode creative @a");
		face(0, 25);
		run("execute at @p run summon minecraft:husk ~-1 ~ ~6 {NoAI:1b}");
		run("execute at @p run summon minecraft:husk ~1 ~ ~7 {NoAI:1b}");
		var floor = this.server.computeOnServer(s -> player(s).level().getBlockState(player(s).blockPosition().offset(0, -1, 6)));
		hold("blockarms:frag_grenade 4");
		use();
		check(count(com.blockarms.explosive.GrenadeEntity.class) == 1, "no grenade was thrown");
		shot("grenade-thrown");
		this.context.waitTicks(52);
		shot("grenade-blast");
		this.context.waitTicks(10);
		check(count(com.blockarms.explosive.GrenadeEntity.class) == 0, "grenade never went off");
		check(this.server.computeOnServer(s -> near(s).stream().allMatch(mob -> mob.getHealth() < mob.getMaxHealth())),
				"grenade did not hurt the husks");
		check(this.server.computeOnServer(s -> player(s).level().getBlockState(player(s).blockPosition().offset(0, -1, 6))) == floor,
				"grenade broke the floor");

		// Flashbang: dazes the mob and blinds the player looking at it.
		clear();
		run("gamemode survival @a");
		run("effect give @a minecraft:resistance infinite 4 true");
		face(0, 25);
		run("execute at @p run summon minecraft:husk ~ ~ ~6");
		hold("blockarms:flashbang");
		use();
		this.context.waitTicks(24);
		shot("flashbang");
		check(this.server.computeOnServer(s -> player(s).hasEffect(ModEffects.FLASHED)), "flashbang did not blind the player");
		check(this.server.computeOnServer(s -> near(s).stream().anyMatch(mob -> mob.hasEffect(ModEffects.FLASHED) && mob.getTarget() == null)),
				"flashbang did not daze the husk");
		this.context.waitTicks(130);
		check(!this.server.computeOnServer(s -> player(s).hasEffect(ModEffects.FLASHED)), "the flash never wore off");
		run("effect clear @a");

		// Landmine: safe for whoever laid it, deadly for a husk.
		clear();
		run("gamemode survival @a");
		face(0, 55);
		hold("blockarms:landmine 2");
		use();
		check(count(com.blockarms.explosive.LandmineEntity.class) == 1, "no landmine was laid");
		this.context.waitTicks(40);
		shot("landmine");
		float health = this.server.computeOnServer(s -> player(s).getHealth());
		this.server.runOnServer(s -> {
			ServerPlayer player = player(s);
			var mine = ((ServerLevel) player.level()).getEntitiesOfClass(com.blockarms.explosive.LandmineEntity.class,
					player.getBoundingBox().inflate(16.0)).get(0);
			player.teleportTo(mine.getX(), mine.getY(), mine.getZ());
		});
		this.context.waitTicks(20);
		check(count(com.blockarms.explosive.LandmineEntity.class) == 1, "landmine went off under its owner");
		check(this.server.computeOnServer(s -> player(s).getHealth()) == health, "owner was hurt by their own mine");

		// Step back, take it back, lay another and walk a husk onto it.
		this.server.runOnServer(s -> {
			ServerPlayer player = player(s);
			var mine = ((ServerLevel) player.level()).getEntitiesOfClass(com.blockarms.explosive.LandmineEntity.class,
					player.getBoundingBox().inflate(16.0)).get(0);
			player.setItemSlot(EquipmentSlot.MAINHAND, net.minecraft.world.item.ItemStack.EMPTY);
			player.setShiftKeyDown(true);
			mine.interact(player, net.minecraft.world.InteractionHand.MAIN_HAND, mine.position());
			player.setShiftKeyDown(false);
		});
		this.context.waitTicks(5);
		check(count(com.blockarms.explosive.LandmineEntity.class) == 0, "landmine could not be taken back");
		run("execute at @p run tp @a ~ ~ ~-3");
		face(0, 30);
		hold("blockarms:landmine");
		use();
		this.context.waitTicks(45);
		check(count(com.blockarms.explosive.LandmineEntity.class) == 1, "second landmine was not laid");
		run("execute at @e[type=blockarms:landmine] run summon minecraft:husk ~ ~ ~ {NoAI:1b}");
		this.context.waitTicks(3);
		shot("landmine-blast");
		check(count(com.blockarms.explosive.LandmineEntity.class) == 0, "landmine did not go off under a husk");
		check(this.server.computeOnServer(s -> near(s).stream().allMatch(mob -> mob.getHealth() < mob.getMaxHealth())), "landmine did no harm");
		// Outdoors: click on grass and on snow, then let a husk walk onto the mine by itself.
		for (String cover : new String[] {"short_grass", "snow"}) {
			clear();
			run("gamemode survival @a");
			run("effect give @a minecraft:resistance infinite 4 true");
			face(0, 30);

			if (cover.equals("short_grass")) {
				run("execute at @p run fill ~-1 ~-1 ~1 ~1 ~-1 ~4 minecraft:grass_block");
			}

			run("execute at @p run fill ~-1 ~ ~2 ~1 ~ ~3 minecraft:" + cover);
			hold("blockarms:landmine");
			use();
			this.context.waitTicks(45);
			check(count(com.blockarms.explosive.LandmineEntity.class) == 1, "no landmine on " + cover);
			check(this.server.computeOnServer(s -> {
				var mines = ((ServerLevel) player(s).level()).getEntitiesOfClass(com.blockarms.explosive.LandmineEntity.class,
						player(s).getBoundingBox().inflate(16.0));
				return !mines.isEmpty() && mines.get(0).armed() && Math.abs(mines.get(0).getY() - player(s).getY()) < 0.01;
			}), "landmine on " + cover + " is not armed on the ground");
			shot("landmine-" + cover);
			// Straight behind the mine, so that the way to the player is over it.
			run("execute at @e[type=blockarms:landmine] run summon minecraft:husk ~ ~ ~4");
			this.context.waitTicks(100);
			check(count(com.blockarms.explosive.LandmineEntity.class) == 0, "a walking husk did not set off the landmine on " + cover);
			run("execute at @p run fill ~-1 ~ ~-1 ~1 ~ ~6 minecraft:air");
		}

		run("effect clear @a");
		run("gamemode creative @a");
		run("kill @e[type=!minecraft:player]");
	}

	private static int loose(MinecraftServer s, Item item) {
		ServerPlayer player = player(s);
		return ((ServerLevel) player.level()).getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, player.getBoundingBox().inflate(16.0))
				.stream().filter(drop -> drop.getItem().getItem() == item).mapToInt(drop -> drop.getItem().getCount()).sum();
	}
}
