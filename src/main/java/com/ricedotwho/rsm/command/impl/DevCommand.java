package com.ricedotwho.rsm.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.ricedotwho.rsm.command.Command;
import com.ricedotwho.rsm.command.api.CommandInfo;
import com.ricedotwho.rsm.core.RSM;
import com.ricedotwho.rsm.core.UniversalSettings;
import com.ricedotwho.rsm.location.Location;
import com.ricedotwho.rsm.managers.SbStatTracker;
import com.ricedotwho.rsm.managers.camera.CameraHandler;
import com.ricedotwho.rsm.managers.dungeon.Dungeon;
import com.ricedotwho.rsm.managers.dungeon.map.DungeonScanner;
import com.ricedotwho.rsm.managers.dungeon.map.UniqueRoom;
import com.ricedotwho.rsm.module.impl.render.Jesus;
import com.ricedotwho.rsm.module.impl.render.hud.Hud;
import com.ricedotwho.rsm.type.Color;
import com.ricedotwho.rsm.utils.ChatUtils;
import com.ricedotwho.rsm.utils.ItemUtils;
import lombok.val;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;
import java.util.Objects;

@CommandInfo(name = "dev", description = "Developer command")
public class DevCommand extends Command {

    @Override
    public LiteralArgumentBuilder<ClientSuggestionProvider> build() {
        return literal(name())
                .then(literal("loc")
                        .executes(_ -> {
                            ChatUtils.chat("Location: {}", Location.getArea());
                            return 1;
                        }))
                .then(literal("skullTexture").executes(_ -> {
                    if (!(mc.hitResult instanceof BlockHitResult hit)) return 0;

                    val texture = hit.getBlockPos().getSkullTexture();

                    ChatUtils.chat("texture: {}", texture);
                    return 1;
                }))
                .then(literal("textures").executes(_ -> {
                    if (!(mc.hitResult instanceof BlockHitResult hit)) return 0;
                    ChatUtils.chat("texture: {}", hit.getBlockPos().getSkullTextureID());
                    return 1;
                }))
                .then(literal("dungeonplayers")
                        .executes(_ -> {
                            ChatUtils.chat("Dungeon players: {}", Dungeon.getPlayers().stream().toList());
                            return 1;
                        }))
                .then(literal("toggleboss")
                        .executes(_ -> {
                            Dungeon.setInBoss(!Dungeon.isInBoss());
                            ChatUtils.chat("Toggled inBoss to: {}", Dungeon.isInBoss());
                            return 1;
                        }))
                .then(literal("icltspmo")
                        .executes(_ -> {
                            UniversalSettings.getTruePlayerModifier().setValue(!UniversalSettings.getTruePlayerModifier().getValue());
                            ChatUtils.chat("All player modifiers " + (UniversalSettings.getTruePlayerModifier().getValue() ? ChatFormatting.GREEN + "enabled" : ChatFormatting.RED + "disabled"));
                            return 1;
                        }))
                .then(literal("sbid")
                        .executes(_ -> {
                            assert mc.player != null;
                            ItemStack heldItem = mc.player.getInventory().getSelectedItem();
                            ChatUtils.chat("sbID: " + ItemUtils.getID(heldItem));
                            return 1;
                        }))
                .then(literal("itemdata")
                        .executes(_ -> {
                            assert mc.player != null;
                            ItemStack heldItem = mc.player.getInventory().getSelectedItem();
                            ChatUtils.chat("Data: " + ItemUtils.getCustomData(heldItem));
                            return 1;
                        }))
                .then(literal("whereami")
                        .executes(_ -> {
                            ChatUtils.chat("Skyblock: " + Location.isInSkyblock() + " Location: " + Location.getArea().getName() + ". Dungeon Floor: " + Location.getFloor().getName() + ". Kuudra Tier: " + Location.getKuudraTier() + ".");
                            return 1;
                        }))
                .then(literal("room")
                        .executes(_ -> {
                            UniqueRoom room = Dungeon.current();
                            if (room == null) {
                                ChatUtils.chat(ChatFormatting.RED + "Room is null");
                            } else {
                                if (room.getInfo() == null) {
                                    ChatUtils.chat("Room: {}, rotation: {}, main is null!, state: {} secrets: {}", room.getName(), room.getRotation(), room.getState(), room.foundSecrets);
                                } else {
                                    ChatUtils.chat("Room: {}, x: {}, z: {}, rotation: {}, state: {} secrets: {} max: {}", room.getInfo().name(), room.getX(), room.getZ(), room.getRotation(), room.getState(), room.foundSecrets, room.getInfo().secrets());
                                }
                            }
                            return 1;
                        }))
                .then(literal("roompos")
                        .executes(_ -> {
                            if (mc.player == null || Dungeon.current() == null || Dungeon.current().getInfo() == null) return 1;

                            ChatUtils.chat("Relative position: {}",
                                    Dungeon.current().getRelativePosition(mc.player.position()));

                            return 1;
                        })
                )
                .then(literal("roomlook")
                        .executes(_ -> {
                            if (mc.player == null || Dungeon.current() == null || Dungeon.current().getInfo() == null || !(mc.hitResult instanceof BlockHitResult result)) return 1;

                            ChatUtils.chat("Relative position: {}",
                                    Dungeon.current().getRelativePositionFixed(result.getBlockPos()));

                            return 1;
                        })
                )
                .then(literal("getcore")
                        .executes(_ -> {
                            var room = Dungeon.current();
                            assert mc.level != null;
                            ChunkAccess chunk = mc.level.getChunk(new BlockPos(room.getX(), 0, room.getZ()));
                            int roomCore = DungeonScanner.getCore(room.getX(), room.getZ(), DungeonScanner.getRoofHeight(room.getX(), room.getZ()), chunk);
                            ChatUtils.chat("Core: {}", roomCore);
                            return 1;
                        })
                )
                .then(literal("setlocation")
                        .then(argument("location", StringArgumentType.word())
                                .executes(ctx -> {
                                    Location.setArea(StringArgumentType.getString(ctx, "location"));
                                    ChatUtils.chat("Set area to: {}", Location.getArea());
                                    return 1;
                                })
                        )
                )
                .then(literal("lore")
                        .executes(_ -> {
                            assert mc.player != null;
                            ChatUtils.chat("Lore: {}", ItemUtils.getLore(mc.player.getInventory().getSelectedItem()));
                            return 1;
                        })
                )
                .then(literal("ultimateEnchant").executes(_ -> {
                    assert mc.player != null;
                    ChatUtils.chat("Lore: {}", ItemUtils.getUltimateEnchant(mc.player.getInventory().getSelectedItem()));
                    return 1;
                }))
                .then(literal("cleanlore")
                        .executes(_ -> {
                            assert mc.player != null;
                            ChatUtils.chat("Clean Lore: {}", ItemUtils.getCleanLore(mc.player.getInventory().getSelectedItem()));
                            return 1;
                        })
                )
                .then(literal("stats")
                        .executes(_ -> {
                            ChatUtils.chat("Stats: {}", SbStatTracker.getStats());
                            return 1;
                        })
                )
                .then(literal("campos")
                        .executes(_ -> {
                            ChatUtils.chat("CameraPos: {}", CameraHandler.getCameraPos());
                            return 1;
                        })
                )
                .then(literal("jesus")
                        .executes(_ -> {
                            Jesus.getInstance().jesus();
                            return 1;
                        })
                )
                .then(literal("dbcharges")
                        .executes(_ -> {
                            assert mc.player != null;
                            ChatUtils.chat("Charges: {}", ItemUtils.getDbCharges(mc.player.getInventory().getSelectedItem()));
                            return 1;
                        })
                )
                .then(literal("ip")
                        .executes(_ -> {
                            ChatUtils.chat("IP: {}", Objects.requireNonNull(mc.getCurrentServer()).ip);
                            return 1;
                        })
                )
                .then(literal("day")
                        .executes(_ -> {
                            assert mc.level != null;
                            ChatUtils.chat("Day: {}", mc.level.getOverworldClockTime() / 24000L);
                            return 1;
                        })
                )
                .then(literal("itemdata")
                        .executes(ignored -> {
                            if (mc.player == null) return 0;
                            Tag tag = ItemStack.CODEC.encodeStart(NbtOps.INSTANCE, mc.player.getMainHandItem()).getOrThrow();
                            ChatUtils.chat(Component.literal("NBT: ").append(NbtUtils.toPrettyComponent(tag)));
                            return 1;
                        })
                )
                .then(literal("huds")
                        .executes(_ -> {
                            RSM.getInstance().getModuleManager().dumpHuds();
                            return 1;
                        })
                )
                .then(literal("TPPos").executes(_ -> {
                    var room = Dungeon.current();
                    if (room == null || !(mc.hitResult instanceof BlockHitResult)) return 1;
                    BlockPos aimPos = ((BlockHitResult) mc.hitResult).getBlockPos();
                    assert mc.level != null;
                    if (mc.level.getBlockState(aimPos).getBlock() != Blocks.END_PORTAL_FRAME) return 1;

                    // Check all 4 corners around the portal frame
                    BlockPos[] corners = {
                            aimPos.offset(1, 0, 1),
                            aimPos.offset(1, 0, -1),
                            aimPos.offset(-1, 0, 1),
                            aimPos.offset(-1, 0, -1)
                    };

                    BlockPos slabPos = null;
                    for (BlockPos corner : corners) {
                        BlockState state = mc.level.getBlockState(corner);
                        if (state.getBlock() == Blocks.SMOOTH_STONE_SLAB) {
                            slabPos = corner;
                            break;
                        }
                    }

                    if (slabPos == null) {
                        ChatUtils.chat("No smooth stone slab found at corners of portal frame.");
                        return 1;
                    }
                    Vec3 frameVec3 = new Vec3(aimPos.getX() + 0.5, aimPos.getY() + 0.5, aimPos.getZ() + 0.5);
                    Vec3 aimSpot = new Vec3(slabPos.getX() + 0.5, slabPos.getY(), slabPos.getZ() + 0.5);

                    Vec3 relativeFrameVec3 = room.getRelativePosition(frameVec3);
                    Vec3 relativeAimSpot = room.getRelativePosition(aimSpot);


                    String result = String.format(
                            Locale.US,
                            "new TPPad(new Pos(%.1f, %.1f, %.1f), new Pos(%.1f, %.1f, %.1f))",
                            relativeFrameVec3.x(), relativeFrameVec3.y(), relativeFrameVec3.z(),
                            relativeAimSpot.x(), relativeAimSpot.y(), relativeAimSpot.z()
                    );

                    mc.keyboardHandler.setClipboard(result);

                    ChatUtils.chat("Copied: " + result);
                    return 1;

                }))
                .then(literal("title")
                        .then(argument("content", StringArgumentType.greedyString())
                                .executes(ctx -> {
                                    Hud.showTitle(StringArgumentType.getString(ctx, "content"), Color.WHITE, 2000);
                                    return 1;
                                })
                        )
                )
                .then(literal("subtitle")
                        .then(argument("content", StringArgumentType.greedyString())
                                .executes(ctx -> {
                                    Hud.showSubTitle(StringArgumentType.getString(ctx, "content"), Color.WHITE, 2000);
                                    return 1;
                                })
                        )
                ).then(literal("nearbyTeams")
                        .executes(_ -> {
                            AABB aabb = new AABB(mc.player.blockPosition()).inflate(10);
                            for (Entity mob : mc.level.getEntities(null, aabb)) {
                                var team = mob.getTeam();
                                if (team == null) {
                                    ChatUtils.chat("a");
                                    return 1;
                                }
                                var prefix = team.getPlayerPrefix();
                                var suffix = team.getPlayerSuffix();
                                var a = team.getName();
                                var b = team.getColor().orElse(null);
                                var c = team.getPlayers();
                                var d = team.getCollisionRule();
                                var f = team.getDeathMessageVisibility();
                                var g = team.isAllowFriendlyFire();
                                RSM.getLogger().info("normal mob prefix: $prefix suffix: $suffix name: $a players: $c color $b collision: $d death msg $f friendly fire: $g");
                                ChatUtils.chat("normal mob prefix: $prefix suffix: $suffix name: $a players: $c color $b collision: $d death msg $f friendly fire: $g");
                            }
                            return 1;
                        })
                );
    }
}
