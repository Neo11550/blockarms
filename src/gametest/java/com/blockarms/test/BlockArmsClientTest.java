package com.blockarms.test;

import com.blockarms.Combat;
import com.blockarms.ModEffects;
import com.blockarms.ModItems;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import net.minecraft.client.CameraType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;

@SuppressWarnings("UnstableApiUsage")
public class BlockArmsClientTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext game = context.worldBuilder().create()) {
			game.getConnection().waitForChunksRender();
			TestServerContext server = game.getServer();
			server.runCommand("difficulty normal");
			server.runCommand("time set noon");
			server.runCommand("gamemode survival @a");
			server.runCommand("effect give @a minecraft:resistance infinite 4 true");
			server.runCommand("execute as @a at @s run tp @s ~ ~ ~ 0 5");
			server.runCommand("item replace entity @a armor.head with blockarms:scramble_helmet");
			server.runCommand("item replace entity @a weapon.mainhand with blockarms:ak47[blockarms:loaded=30]");

			server.runCommand("execute at @p run summon minecraft:enderman ~ ~ ~5 {NoAI:1b}");
			context.waitTicks(60);
			context.takeScreenshot("1-enderman-screen");
			context.waitTicks(7);
			context.takeScreenshot("1b-enderman-screen-later");
			server.runCommand("kill @e[type=minecraft:enderman]");

			server.runCommand("execute at @p run summon minecraft:husk ~-2 ~ ~7 {NoAI:1b}");
			server.runCommand("execute at @p run summon minecraft:creeper ~2 ~ ~7 {NoAI:1b}");
			server.runCommand("execute at @p run summon minecraft:spider ~5 ~ ~ {NoAI:1b}");
			server.runCommand("execute at @p run summon minecraft:wither_skeleton ~ ~ ~-6 {NoAI:1b}");
			context.waitTicks(20);
			server.runOnServer(s -> {
				var player = s.getPlayerList().getPlayers().get(0);
				mobs(s).forEach(mob -> mob.setTarget(player));
			});
			context.waitTicks(40);
			context.takeScreenshot("2-threat-bar");
			server.runCommand("kill @e[type=!minecraft:player]");
			context.waitTicks(30);

			// Hit zones, using straight shots from in front of a husk.
			server.runCommand("execute at @p run summon minecraft:husk ~ ~ ~6 {NoAI:1b,Rotation:[180f,0f]}");
			context.waitTicks(10);
			server.runOnServer(s -> {
				Mob husk = mobs(s).get(0);
				husk.yBodyRot = 180.0F;
				expect(husk, 0.0, 1.7, Combat.Part.HEAD);
				expect(husk, 0.0, 1.1, Combat.Part.BODY);
				expect(husk, 0.27, 1.1, Combat.Part.ARM);
				expect(husk, 0.1, 0.4, Combat.Part.LEG);
			});

			// Left click must fire and hurt what is under the crosshair.
			context.getInput().holdKey(options -> options.keyAttack);
			context.waitTicks(3);
			context.takeScreenshot("3-shooting");
			String input = context.computeOnClient(c -> "keyDown=" + c.options.keyAttack.isDown()
					+ " grabbed=" + c.mouseHandler.isMouseGrabbed());
			context.getInput().releaseKey(options -> options.keyAttack);
			context.waitTicks(4);
			context.takeScreenshot("3b-blood");
			server.runOnServer(s -> {
				var player = s.getPlayerList().getPlayers().get(0);
				Mob husk = mobs(s).stream().filter(mob -> mob.getType() == EntityTypes.HUSK).findFirst().orElse(null);

				if (husk != null && husk.getHealth() >= husk.getMaxHealth()) {
					throw new AssertionError("Left click did not damage the husk. " + input + " loaded="
							+ player.getMainHandItem().get(ModItems.LOADED) + " husk=" + husk.position());
				}
			});
			server.runCommand("execute as @a at @s run tp @s ~ ~ ~ 0 30");
			context.waitTicks(30);
			context.takeScreenshot("3c-blood-on-ground");
			server.runCommand("execute as @a at @s run tp @s ~ ~ ~ 0 5");
			server.runCommand("effect give @a blockarms:bleeding 3");
			context.waitTicks(8);
			context.takeScreenshot("3d-bleeding-player");
			server.runCommand("kill @e[type=!minecraft:player]");
			context.waitTicks(30);

			// One real pistol shot into the leg of a tough husk: it must slow and bleed.
			server.runCommand("item replace entity @a weapon.mainhand with blockarms:glock17[blockarms:loaded=17]");
			summonTarget(server);
			server.runCommand("execute as @a at @s run tp @s ~ ~ ~ 0 11.5");
			context.waitTicks(20);
			tap(context);
			float wounded = server.computeOnServer(s -> {
				Mob husk = mobs(s).get(0);

				if (!husk.hasEffect(MobEffects.SLOWNESS) || !husk.hasEffect(ModEffects.BLEEDING)) {
					throw new AssertionError("Leg shot: slow=" + husk.hasEffect(MobEffects.SLOWNESS) + " bleeding="
							+ husk.hasEffect(ModEffects.BLEEDING) + " health=" + husk.getHealth());
				}

				return husk.getHealth();
			});
			context.waitTicks(90);
			server.runOnServer(s -> {
				if (mobs(s).get(0).getHealth() >= wounded) {
					throw new AssertionError("Bleeding did not drain health");
				}
			});
			server.runCommand("kill @e[type=!minecraft:player]");
			context.waitTicks(30);

			// Head shot: always either dead or knocked out.
			summonTarget(server);
			server.runCommand("execute as @a at @s run tp @s ~ ~ ~ 0 -1.3");
			context.waitTicks(20);
			tap(context);
			server.runOnServer(s -> {
				for (Mob husk : mobs(s)) {
					if (!husk.hasEffect(ModEffects.KNOCKED_OUT)) {
						throw new AssertionError("Head shot left the husk standing with health " + husk.getHealth());
					}
				}
			});
			server.runCommand("kill @e[type=!minecraft:player]");
			server.runCommand("execute as @a at @s run tp @s ~ ~ ~ 0 5");
			server.runCommand("item replace entity @a weapon.mainhand with blockarms:ak47[blockarms:loaded=30]");
			context.waitTicks(30);

			context.getInput().holdKey(options -> options.keyUse);
			context.waitTicks(15);
			context.takeScreenshot("4-aiming");
			context.getInput().releaseKey(options -> options.keyUse);

			server.runCommand("effect give @a blockarms:arm_wound 3");
			context.waitTicks(20);
			context.takeScreenshot("5-wounded-arm");
			context.waitTicks(60);

			// Knocked-out mob and player.
			server.runCommand("execute at @p run summon minecraft:husk ~-1 ~ ~4 {Rotation:[90f,0f]}");
			server.runCommand("execute at @p run summon minecraft:pig ~2 ~ ~4 {Rotation:[0f,0f]}");
			context.waitTicks(10);
			server.runOnServer(s -> mobs(s).forEach(Combat::knockOut));
			server.runCommand("execute as @a at @s run tp @s ~ ~ ~ 0 25");
			context.waitTicks(40);
			context.takeScreenshot("6-knocked-out-mobs");
			server.runOnServer(s -> {
				Mob husk = mobs(s).get(0);

				if (husk.getPose() != Pose.SWIMMING) {
					throw new AssertionError("Knocked-out mob is not lying down: " + husk.getPose());
				}
			});
			server.runCommand("effect give @a blockarms:knocked_out 30 0 true");
			context.waitTicks(20);
			context.takeScreenshot("7-knocked-out-first-person");
			context.runOnClient(client -> {
				if (client.player.getPose() != Pose.SWIMMING || !client.player.hasEffect(ModEffects.KNOCKED_OUT)) {
					throw new AssertionError("Knocked-out player is not crawling");
				}

				client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			});
			server.runCommand("execute as @a at @s run tp @s ~ ~ ~ 0 40");
			context.waitTicks(10);
			context.takeScreenshot("8-knocked-out-third-person");
			server.runCommand("effect clear @a blockarms:knocked_out");
			server.runCommand("kill @e[type=!minecraft:player]");
			server.runCommand("execute as @a at @s run tp @s ~ ~ ~ 0 0");
			context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
			context.waitTicks(40);
			context.takeScreenshot("9-helmet");
			context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
		}
	}

	private static void summonTarget(TestServerContext server) {
		server.runCommand("execute at @p run summon minecraft:husk ~ ~ ~6 {NoAI:1b,Rotation:[180f,0f],Health:100f,attributes:[{id:\"minecraft:max_health\",base:100}]}");
	}

	private static void tap(ClientGameTestContext context) {
		context.getInput().holdKey(options -> options.keyAttack);
		context.waitTicks(2);
		context.getInput().releaseKey(options -> options.keyAttack);
		context.waitTicks(8);
	}

	private static java.util.List<Mob> mobs(MinecraftServer server) {
		var player = server.getPlayerList().getPlayers().get(0);
		return ((net.minecraft.server.level.ServerLevel) player.level())
				.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(20.0), Mob::isAlive);
	}

	private static void expect(Mob mob, double sideways, double up, Combat.Part expected) {
		Vec3 from = new Vec3(mob.getX() + sideways, mob.getY() + up, mob.getZ() - 2.0);
		Combat.Part got = Combat.part(mob, from, new Vec3(0.0, 0.0, 3.9));

		if (got != expected) {
			throw new AssertionError("Shot at " + sideways + "," + up + " hit " + got + ", expected " + expected);
		}
	}
}
