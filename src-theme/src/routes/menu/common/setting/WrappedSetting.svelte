<script lang="ts">
    import type {BooleanSetting as TBooleanSetting, ModuleSetting,} from "../../../../integration/types";
    import {fade} from "svelte/transition";
    import SwitchSetting from "./SwitchSetting.svelte";
    import GenericSetting from "../../../clickgui/setting/common/GenericSetting.svelte";
    import {convertToSpacedString} from "../../../../theme/theme_config";
    import {escapeLayer} from "../../../../integration/escape";

    interface Props {
        value: NesterSetting,
        path: string
    }

    interface NesterSetting {
        name: string;
        valueType: string;
        value: ModuleSetting[];
    }

    const {value = $bindable(), path}: Props = $props();

    const enabledSetting = value.value[0] as TBooleanSetting;

    let expanded = $state(false);
    let wrappedSettingElement: HTMLElement;
    let headerElement: HTMLElement;

    function handleWrapperClick(e: MouseEvent) {
        if (!expanded) {
            expanded = true;
        } else {
            expanded = !headerElement.contains(e.target as Node);
        }
    }

    function handleWindowClick(e: MouseEvent) {
        if (!wrappedSettingElement) return;

        const node = e.target as HTMLElement;

        if (!wrappedSettingElement.contains(node)
            && !node.classList.contains("option")) { // Don't close when a select option is pressed
            expanded = false;
        }
    }

    const layer = escapeLayer(() => expanded = false);
    $effect(() => layer.setOpen(expanded));
</script>

<svelte:window on:click={handleWindowClick}/>

<!-- svelte-ignore a11y_click_events_have_key_events -->
<!-- svelte-ignore a11y_no_static_element_interactions -->
<div class="wrapped-setting" class:expanded class:has-nested-settings={value.value.length > 0}
     onclick={handleWrapperClick} bind:this={wrappedSettingElement}>
    <div class="header" bind:this={headerElement}>
        {#if value.valueType === "TOGGLEABLE"}
            <SwitchSetting title={convertToSpacedString(value.name)} bind:value={enabledSetting.value}/>
        {:else if value.valueType === "CONFIGURABLE"}
            <span class="configurable-title">{convertToSpacedString(value.name)}</span>
        {:else }
            Unsupported value type {value.valueType}
        {/if}
        {#if value.value.length > 0}
            <img src="img/menu/icon-select-arrow.svg" alt="">
        {/if}
    </div>

    {#if expanded && value.value.length > 0}
        <div class="nested-settings" transition:fade|global={{ duration: 140 }}>
            {#each value.value as setting, i (setting.name)}
                <GenericSetting {path} bind:setting={value.value[i]} on:change/>
            {/each}
        </div>
    {/if}
</div>

<style lang="scss">

  .configurable-title {
    color: var(--menu-text-color);
    font-size: 20px;
    font-weight: 500;
  }

  .wrapped-setting {
    position: relative;
    min-width: 300px;

    &.has-nested-settings {
      cursor: pointer;

      .header {
        background-color: var(--menu-wrapped-setting-header-background-color);
        height: 60px;
        padding: 0 18px;
        display: flex;
        column-gap: 20px;
        align-items: center;
        justify-content: space-between;
        border: solid 1px var(--control-border-color);
        border-radius: 8px;
      }
    }
  }

  .nested-settings {
    position: absolute;
    top: calc(100% + 6px);
    z-index: 1000;
    border: solid 1px var(--glass-border-color);
    border-radius: 6px;
    box-shadow: var(--glass-popup-shadow);
    background-color: var(--menu-wrapped-setting-content-background-color);
    padding: 10px 13px;
    zoom: 1.5;
    width: 100%;
  }
</style>

