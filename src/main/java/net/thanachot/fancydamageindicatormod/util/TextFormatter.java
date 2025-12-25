package net.thanachot.fancydamageindicatormod.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.ChatFormatting;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class for formatting damage indicator text with color codes and
 * placeholders.
 */
public class TextFormatter {

    // Pattern for legacy color codes (§ or &)
    private static final Pattern COLOR_CODE_PATTERN = Pattern.compile("[§&]([0-9a-fk-or])");

    /**
     * Formats a damage string with placeholders replaced.
     * 
     * @param format        The format string with placeholders
     * @param damage        The damage amount
     * @param currentHealth Current health after damage
     * @param maxHealth     Maximum health
     * @param entityName    Name of the damaged entity
     * @return A formatted Component
     */
    /**
     * Formats a floating point number. Removes trailing .0 if present.
     */
    private static String formatNumber(float value) {
        if (value == (long) value) {
            return String.format("%d", (long) value);
        } else {
            return String.format("%.1f", value);
        }
    }

    public static Component formatDamage(String format, float damage, float currentHealth,
            float maxHealth, String entityName) {
        String text = format
                .replace("{damage}", formatNumber(damage))
                .replace("{currenthealth}", formatNumber(Math.max(0, currentHealth)))
                .replace("{maxhealth}", formatNumber(maxHealth))
                .replace("{mobname}", entityName);

        return parseColorCodes(text);
    }

    public static Component formatHeal(String format, float healAmount, float currentHealth,
            float maxHealth, String entityName) {
        String text = format
                .replace("{healamount}", formatNumber(healAmount))
                .replace("{currenthealth}", formatNumber(currentHealth))
                .replace("{maxhealth}", formatNumber(maxHealth))
                .replace("{mobname}", entityName);

        return parseColorCodes(text);
    }

    /**
     * Parses legacy color codes (§ or &) and converts them to a Component.
     */
    public static Component parseColorCodes(String text) {
        // First normalize & to §
        text = text.replace("&", "§");

        MutableComponent result = Component.empty();
        StringBuilder currentSegment = new StringBuilder();
        Style currentStyle = Style.EMPTY;

        int i = 0;
        while (i < text.length()) {
            if (text.charAt(i) == '§' && i + 1 < text.length()) {
                // Append current segment with current style
                if (currentSegment.length() > 0) {
                    result = result.append(Component.literal(currentSegment.toString()).withStyle(currentStyle));
                    currentSegment = new StringBuilder();
                }

                char code = text.charAt(i + 1);
                currentStyle = applyColorCode(currentStyle, code);
                i += 2;
            } else {
                currentSegment.append(text.charAt(i));
                i++;
            }
        }

        // Append remaining segment
        if (currentSegment.length() > 0) {
            result = result.append(Component.literal(currentSegment.toString()).withStyle(currentStyle));
        }

        return result;
    }

    /**
     * Applies a color code to a style.
     */
    private static Style applyColorCode(Style style, char code) {
        return switch (Character.toLowerCase(code)) {
            case '0' -> style.withColor(ChatFormatting.BLACK);
            case '1' -> style.withColor(ChatFormatting.DARK_BLUE);
            case '2' -> style.withColor(ChatFormatting.DARK_GREEN);
            case '3' -> style.withColor(ChatFormatting.DARK_AQUA);
            case '4' -> style.withColor(ChatFormatting.DARK_RED);
            case '5' -> style.withColor(ChatFormatting.DARK_PURPLE);
            case '6' -> style.withColor(ChatFormatting.GOLD);
            case '7' -> style.withColor(ChatFormatting.GRAY);
            case '8' -> style.withColor(ChatFormatting.DARK_GRAY);
            case '9' -> style.withColor(ChatFormatting.BLUE);
            case 'a' -> style.withColor(ChatFormatting.GREEN);
            case 'b' -> style.withColor(ChatFormatting.AQUA);
            case 'c' -> style.withColor(ChatFormatting.RED);
            case 'd' -> style.withColor(ChatFormatting.LIGHT_PURPLE);
            case 'e' -> style.withColor(ChatFormatting.YELLOW);
            case 'f' -> style.withColor(ChatFormatting.WHITE);
            case 'k' -> style.withObfuscated(true);
            case 'l' -> style.withBold(true);
            case 'm' -> style.withStrikethrough(true);
            case 'n' -> style.withUnderlined(true);
            case 'o' -> style.withItalic(true);
            case 'r' -> Style.EMPTY; // Reset
            default -> style;
        };
    }
}
