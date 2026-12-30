package io.github.dragon826307.dragontech.api.config;

import io.github.dragon826307.dragontech.api.text.BuiltText;
import io.github.dragon826307.dragontech.api.text.TextBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import lombok.Getter;
import lombok.Synchronized;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

public abstract class AbstractConfigType<T> {
    private static final AtomicInteger ID_GENERATOR = new AtomicInteger(1);

    @Getter
    private final int RUNTIME_ID;
    @Getter
    private final String KEY;
    private final Class<T> type;
    @Getter
    private final T defaultValue;
    private final ConfigValidator<T> configValidator;
    private final StringParser<String,@Nullable T> stringParser;

    @Getter
    private final BuiltText name;
    private final BuiltText description;
    private final ConfigParser<T> configParser;
    private final BuildAsCommand shouldBuild;
    private final InvalidReason invalidReason;
    private final Supplier<List<String>> suggestionsSupplier;
    private final Runnable postProcessor;
    @Getter
    private final ConfigProject.UpdateCommandTreeFlags updateCommandTreeFlag;

    @Deprecated
    public abstract String typeName();
    public static <S extends AbstractConfigType<T>, T> S register(AbstractConfigType<T> config) {
        return ConfigProjectManager.register(config);
    }

    protected AbstractConfigType(AbstractConfigBuilder<T, ?> builder) {
        this.RUNTIME_ID = ID_GENERATOR.getAndIncrement();
        this.KEY = builder.getKEY();
        this.type = builder.getType();
        this.defaultValue = builder.getDefaultValue();
        this.configValidator = builder.getConfigValidator();
        this.stringParser = builder.getStringParser();
        this.name = builder.getName();
        this.description = builder.getDescription();
        this.configParser = builder.getConfigParser();
        this.shouldBuild = builder.getShouldBuild();
        this.invalidReason = builder.getInvalidReason();
        this.suggestionsSupplier = builder.getSuggestionsSupplier();
        this.postProcessor = builder.getPostProcessor();
        this.updateCommandTreeFlag = builder.getUpdateCommandTreeFlag();
    }

    @FunctionalInterface
    public interface ConfigParser<T> {
        @NonNull String parseConfigToString(@NonNull T configValue);
    }
    @FunctionalInterface
    public interface StringParser<@NonNull String,@NonNull T> {
        @Nullable T parseStringToConfig(@NonNull String string, InvalidReason invalidReason);
    }
    @FunctionalInterface
    public interface ConfigValidator<@NonNull T> {
        boolean check(@NonNull T value, InvalidReason invalidReason);
    }
    @FunctionalInterface
    public interface BuildAsCommand {
        boolean shouldBuild();
    }

    public Class<T> getConfigType() {
        return type;
    }
    public boolean isConfigValueValid(T value) {
        invalidReason.text = AbstractConfigBuilder.DEFAULT_INVALID_REASON;
        return configValidator.check(value, invalidReason);
    }
    public T parseStringToConfig(@NonNull String string) {
        invalidReason.text = AbstractConfigBuilder.DEFAULT_INVALID_REASON;
        return stringParser.parseStringToConfig(string, invalidReason);
    }
    public BuiltText getInvalidReason() {
        return invalidReason.getBuiltText();
    }
    public BuiltText getDescription() {
        return description.parse();
    }

    public String parseConfigToString(@Nullable T configValue) {
        if (configValue == null) return null;
        return configParser.parseConfigToString(configValue);
    }
    public boolean shouldBuildAsCommand() {
        return shouldBuild.shouldBuild();
    }
    public String[] getSuggestions() {
        return suggestionsSupplier.get().toArray(new String[0]);
    }
    public void runPostProcessor() {
        postProcessor.run();
    }
    public static class InvalidReason {
        private BuiltText text;
        public InvalidReason set(Supplier<BuiltText> text) {
            if (text != null) {
                this.text = text.get();
            } else {
                this.text = TextBuilder.empty();
            }
            return this;
        }
        public BuiltText getBuiltText() {
            return text;
        }
    }
}
