<script lang="ts">
    import type {KeySetting, ModuleSetting} from "../../../integration/types";
    import {convertToSpacedString, spaceSeperatedNames} from "../../../theme/theme_config";
    import {getPrintableKeyName} from "../../../integration/rest";
    import {createEventDispatcher} from "svelte";
    import {listen} from "../../../integration/ws";
    import type {KeyboardKeyEvent, MouseButtonEvent} from "../../../integration/events";
    import {isClickGuiScreen, UNKNOWN_KEY} from "../../../util/utils";
    import {escapeLayer} from "../../../integration/escape";

    export let setting: ModuleSetting;

    const cSetting = setting as KeySetting;

    const dispatch = createEventDispatcher();

    let isHovered = false;
    let binding = false;
    let printableKeyName = "";

    $: {
        if (cSetting.value !== UNKNOWN_KEY) {
            getPrintableKeyName(cSetting.value)
                .then(printableKey => {
                    printableKeyName = printableKey.localized;
                });
        }
    }

    async function toggleBinding() {
        if (binding) {
            cSetting.value = UNKNOWN_KEY;
        }

        binding = !binding;

        setting = {...cSetting};

        dispatch("change");
    }

    const layer = escapeLayer(toggleBinding);
    $: layer.setOpen(binding);

    listen("keyboardKey", async (e: KeyboardKeyEvent) => {
        if (!isClickGuiScreen(e.screen)) {
            return;
        }

        if (!binding) {
            return;
        }

        binding = false;

        if (e.keyCode !== 27 /* SDLK_ESCAPE */) {
            cSetting.value = e.key;
        } else {
            cSetting.value = UNKNOWN_KEY;
        }

        setting = {...cSetting};

        dispatch("change");
    });

    listen("mouseButton", async (e: MouseButtonEvent) => {
        if (!isClickGuiScreen(e.screen)) {
            return;
        }

        if (!binding || (e.button === 1 /* SDL_BUTTON_LEFT */ && isHovered)) {
            return;
        }

        binding = false;

        cSetting.value = e.key;

        setting = {...cSetting};

        dispatch("change");
    })
</script>

<div class="setting">
    <span class="name" aria-hidden="true">{$spaceSeperatedNames ? convertToSpacedString(cSetting.name) : cSetting.name}</span>
    <!-- Takes the next key, so it has to stay focused -->
    <button
            type="button"
            class="change-bind"
            class:binding
            data-keep-focus
            on:click={toggleBinding}
            on:mouseenter={() => isHovered = true}
            on:mouseleave={() => isHovered = false}
    >
        <span class="visually-hidden">{$spaceSeperatedNames ? convertToSpacedString(cSetting.name) : cSetting.name}:</span>
        {#if binding}
            Press any key
        {:else if cSetting.value === UNKNOWN_KEY}
            <span class="none">None</span>
        {:else}
            {printableKeyName}
        {/if}
    </button>
</div>

<style lang="scss">
  @use "../setting-layout" as *;

  .setting {
    @include labelled-control;
  }

  .name {
    @include label;
  }

  .change-bind {
    @include button;
    width: 100%;

    &.binding {
      border: dashed 1px var(--clickgui-input-focus-border-color);
      box-shadow: 0 0 0 3px var(--accent-glow-color);
    }
  }

  .none {
    color: var(--clickgui-text-dimmed-color);
  }
</style>
