<script lang="ts">
    import {createEventDispatcher} from "svelte";
    import {slide} from "svelte/transition";
    import type {ChoiceSetting, ModuleSetting,} from "../../../integration/types";
    import ExpandArrow from "./common/ExpandArrow.svelte";
    import GenericSetting from "./common/GenericSetting.svelte";
    import {setItem} from "../../../integration/persistent_storage";
    import {convertToSpacedString, spaceSeperatedNames} from "../../../theme/theme_config";
    import Dropdown from "./common/Dropdown.svelte";
    import {motion} from "../../../util/motion";

    export let setting: ModuleSetting;
    export let path: string;

    const cSetting = setting as ChoiceSetting;
    const thisPath = `${path}.${cSetting.name}`;

    const dispatch = createEventDispatcher();
    const options = Object.keys(cSetting.choices);
    let expanded = localStorage.getItem(thisPath) === "true";

    let nestedSettings = cSetting.choices[cSetting.active]
        .value as ModuleSetting[];
    $: nestedSettings = cSetting.choices[cSetting.active]
        .value as ModuleSetting[];
    $: expandable = nestedSettings.length > 0;

    $: setItem(thisPath, expanded.toString());

    function handleChange() {
        setting = { ...cSetting };
        dispatch("change");
    }

    function toggleExpanded() {
        if (expandable) {
            expanded = !expanded;
        }
    }
</script>

<div class="setting">
    <!-- svelte-ignore a11y-no-static-element-interactions -->
    <div class="head" class:expandable on:contextmenu|preventDefault={toggleExpanded}>
        <Dropdown
            bind:value={cSetting.active}
            {options}
            name={$spaceSeperatedNames ? convertToSpacedString(cSetting.name) : cSetting.name}
            on:change={handleChange}
        />
        {#if expandable}
            <ExpandArrow bind:expanded label="{$spaceSeperatedNames ? convertToSpacedString(cSetting.name) : cSetting.name} settings"/>
        {/if}
    </div>

    {#if expanded && expandable}
        <div class="nested-settings" transition:slide={{duration: motion(120)}}>
            {#each nestedSettings as setting (`${cSetting.active}.${setting.name}`)}
                <GenericSetting path={thisPath} bind:setting={setting} on:change={handleChange} />
            {/each}
        </div>
    {/if}
</div>

<style lang="scss">
  @use "../setting-layout" as *;

  .setting {
    padding: 7px 0;
  }

  .head.expandable {
    /* Leaves room for the arrow */
    --control-width: 264px;

    display: grid;
    grid-template-columns: minmax(0, 1fr) max-content;
    align-items: end;
    column-gap: 4px;
  }

  .nested-settings {
    @include group-content;
  }
</style>
