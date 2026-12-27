package net.pixeldreamstudios.attributepanel.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.util.GsonHelper;

@Environment(EnvType.CLIENT)
public sealed interface GuiScaling permits GuiScaling.Stretch, GuiScaling.Tile, GuiScaling.NineSlice {
    Stretch DEFAULT = new Stretch();
    MetadataSectionSerializer<GuiScaling> SERIALIZER = new Serializer();

    record Stretch() implements GuiScaling {
    }

    record Tile(int width, int height) implements GuiScaling {
    }

    record NineSlice(int width, int height, Border border) implements GuiScaling {
        public record Border(int left, int top, int right, int bottom) {
        }
    }

    final class Serializer implements MetadataSectionSerializer<GuiScaling> {
        private static final String SECTION = "gui";
        private static final String SCALING = "scaling";
        private static final String TYPE = "type";
        private static final String WIDTH = "width";
        private static final String HEIGHT = "height";
        private static final String BORDER = "border";
        private static final String LEFT = "left";
        private static final String TOP = "top";
        private static final String RIGHT = "right";
        private static final String BOTTOM = "bottom";
        private static final String STRETCH = "stretch";
        private static final String TILE = "tile";
        private static final String NINE_SLICE = "nine_slice";

        @Override
        public String getMetadataSectionName() {
            return SECTION;
        }

        @Override
        public GuiScaling fromJson(JsonObject json) {
            if (!json.has(SCALING)) {
                return DEFAULT;
            }
            JsonObject scaling = GsonHelper.getAsJsonObject(json, SCALING);
            String type = GsonHelper.getAsString(scaling, TYPE);
            return switch (type) {
                case STRETCH -> DEFAULT;
                case TILE -> new Tile(positive(scaling, WIDTH), positive(scaling, HEIGHT));
                case NINE_SLICE -> new NineSlice(positive(scaling, WIDTH), positive(scaling, HEIGHT), border(scaling.get(BORDER)));
                default -> throw new JsonParseException("Unknown gui scaling type " + type);
            };
        }

        private static NineSlice.Border border(JsonElement element) {
            if (element == null) {
                throw new JsonParseException("Missing " + BORDER);
            }
            if (element.isJsonPrimitive()) {
                int size = nonNegative(GsonHelper.convertToInt(element, BORDER), BORDER);
                return new NineSlice.Border(size, size, size, size);
            }
            JsonObject border = GsonHelper.convertToJsonObject(element, BORDER);
            return new NineSlice.Border(
                    nonNegative(GsonHelper.getAsInt(border, LEFT), LEFT),
                    nonNegative(GsonHelper.getAsInt(border, TOP), TOP),
                    nonNegative(GsonHelper.getAsInt(border, RIGHT), RIGHT),
                    nonNegative(GsonHelper.getAsInt(border, BOTTOM), BOTTOM));
        }

        private static int positive(JsonObject json, String key) {
            int value = GsonHelper.getAsInt(json, key);
            if (value <= 0) {
                throw new JsonParseException(key + " must be positive, was " + value);
            }
            return value;
        }

        private static int nonNegative(int value, String key) {
            if (value < 0) {
                throw new JsonParseException(key + " must not be negative, was " + value);
            }
            return value;
        }
    }
}
