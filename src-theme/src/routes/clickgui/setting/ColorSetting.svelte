<script lang="ts">
    import "@simonwep/pickr/dist/themes/classic.min.css";
    import "./pickr.scss";
    import {createEventDispatcher, onMount, tick} from "svelte";
    import type {ColorSetting, ModuleSetting,} from "../../../integration/types.js";
    import Pickr from "@simonwep/pickr";
    import {convertToSpacedString, spaceSeperatedNames} from "../../../theme/theme_config";
    import {intToRgba, rgbaToHex, rgbaToInt} from "../../../integration/util";
    import {escapeLayer} from "../../../integration/escape";

    export let setting: ModuleSetting;

    const cSetting = setting as ColorSetting;

    const dispatch = createEventDispatcher();

    let colorPicker: HTMLElement;
    let pickr: Pickr;
    let hidden = true;

    let hex = rgbaToHex(intToRgba(cSetting.value));

    const layer = escapeLayer(() => hidden = true);
    $: layer.setOpen(!hidden);

    onMount(() => {
        pickr = Pickr.create({
            el: colorPicker,
            theme: "classic",
            showAlways: true,
            inline: true,
            default: rgbaToHex(intToRgba(cSetting.value)),

            components: {
                preview: false,
                opacity: true,
                hue: true,

                interaction: {
                    hex: false,
                    rgba: false,
                    hsla: false,
                    hsva: false,
                    cmyk: false,
                    input: false,
                    clear: false,
                    save: false,
                },
            },
        });

        pickr.on("change", (v: any) => {
            hex = v.toHEXA().toString();

            const [r, g, b, a] = v.toRGBA();
            const rgba = [r, g, b, a * 255];

            cSetting.value = rgbaToInt(rgba);
            setting = { ...cSetting };
            dispatch("change");
        });
    });

    async function togglePicker() {
        hidden = !hidden;
        if (!hidden) {
            await tick();
            // It could not place its handles while it had no size. Silent, as the color stays the same.
            pickr.setColor(hex, true);
        }
    }

    function handleValueInput() {
        pickr.setColor(hex);
    }
</script>

<div class="setting">
    <div class="name">{$spaceSeperatedNames ? convertToSpacedString(cSetting.name) : cSetting.name}</div>
    <div class="value-spot">
        <input
            class="value"
            aria-label={$spaceSeperatedNames ? convertToSpacedString(cSetting.name) : cSetting.name}
            bind:value={hex}
            on:input={handleValueInput}
        />
        <button
            type="button"
            class="color-pickr-button"
            aria-label="{$spaceSeperatedNames ? convertToSpacedString(cSetting.name) : cSetting.name} picker"
            aria-expanded={!hidden}
            on:click={togglePicker}
            style="background-color: {hex};"
        ></button>
    </div>
    <!-- svelte-ignore a11y_consider_explicit_label -->
    <div class="color-picker" class:hidden>
        <!-- svelte-ignore element_invalid_self_closing_tag -->
        <button bind:this={colorPicker} />
    </div>
</div>

<style lang="scss">
  @use "../setting-layout" as *;

  .setting {
    @include labelled-control;
  }

  .name {
    @include label;
  }

  .value-spot {
    display: flex;
    column-gap: 5px;
  }

  .value {
    @include field;
    flex: 1;
    text-transform: uppercase;
  }

  .color-pickr-button {
    flex: 0 0 auto;
    width: 44px;
    border-radius: 7px;
    cursor: pointer;
  }

  .color-picker {
    @include wide {
      grid-column: 2;
    }
  }

  .hidden {
    display: none;
  }
</style>
