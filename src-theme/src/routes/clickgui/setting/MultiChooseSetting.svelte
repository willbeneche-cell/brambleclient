<script lang="ts">
    import {createEventDispatcher} from "svelte";
    import type {ModuleSetting, MultiChooseSetting,} from "../../../integration/types";
    import {slide} from "svelte/transition";
    import {convertToSpacedString, spaceSeperatedNames} from "../../../theme/theme_config";
    import ExpandArrow from "./common/ExpandArrow.svelte";
    import {setItem} from "../../../integration/persistent_storage";
    import {motion} from "../../../util/motion";

    export let setting: ModuleSetting;
    export let path: string;

    const cSetting = setting as MultiChooseSetting;
    const thisPath = `${path}.${cSetting.name}`;

    let errorValue: string | null = null;
    let timeoutId: ReturnType<typeof setTimeout>;

    const dispatch = createEventDispatcher();

    function handleChange(v: string) {
        if (cSetting.value.includes(v)) {
            const filtered = cSetting.value.filter(item => item !== v);

            if (filtered.length === 0 && !cSetting.canBeNone) {
                // Doesn't remove the element because in this case the value will be empty
                // And indicate the value
                errorValue = v
                clearTimeout(timeoutId);
                timeoutId = setTimeout(() => errorValue = null, 300);

                return;
            }

            cSetting.value = filtered;
        } else {
            cSetting.value = [...cSetting.value, v]
        }

        setting = {...cSetting};
        dispatch("change");
    }

    let expanded = localStorage.getItem(thisPath) === "true";

    $: setItem(thisPath, expanded.toString());

    function toggleExpanded() {
        expanded = !expanded;
    }
</script>

<div class="setting">
    <!-- svelte-ignore a11y-no-static-element-interactions -->
    <div class="head" on:contextmenu|preventDefault={toggleExpanded}>
        <div class="title">{$spaceSeperatedNames ? convertToSpacedString(cSetting.name) : cSetting.name}</div>
        <div class="amount">{cSetting.value.length}/{cSetting.choices.length}</div>
        <ExpandArrow bind:expanded cover label={$spaceSeperatedNames ? convertToSpacedString(cSetting.name) : cSetting.name}/>
    </div>

    {#if expanded}
        <div class="choices" transition:slide={{duration: motion(150), axis: "y"}}>
            {#each cSetting.choices as choice (choice)}
                <button
                        type="button"
                        class="choice"
                        aria-pressed={cSetting.value.includes(choice)}
                        class:error={errorValue === choice}
                        on:click={() => {
                            handleChange(choice)
                        }}
                >
                    {$spaceSeperatedNames ? convertToSpacedString(choice) : choice}
                </button>
            {/each}
        </div>
    {/if}
</div>

<style lang="scss">
  @use "../setting-layout" as *;

  .setting {
    padding: 5px 0;
  }

  .head {
    @include group-head;
  }

  .title {
    @include group-title;
    flex: 1;
  }

  .amount {
    color: var(--clickgui-text-dimmed-color);
    font-size: 13px;
    font-variant-numeric: tabular-nums;
  }

  .choices {
    @include group-content;
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
    padding-block: 6px;
  }

  .choice {
    display: flex;
    align-items: center;
    column-gap: 7px;
    min-height: 30px;
    padding: 4px 11px;
    border: solid 1px var(--control-border-color);
    border-radius: 7px;
    background-color: var(--clickgui-button-background-color);
    color: var(--clickgui-text-color);
    font-family: "Inter", sans-serif;
    font-size: 13px;
    font-weight: 500;
    overflow-wrap: anywhere;
    cursor: pointer;
    transition: background-color 120ms ease, border-color 120ms ease;

    &:hover {
      border-color: var(--accent-color);
    }

    &[aria-pressed="true"] {
      border-color: var(--clickgui-selection-chip-selected-border-color);
      background-color: var(--clickgui-selection-chip-selected-background-color);

      &::before {
        @include masked-icon("menu/icon-tick", 11px);
        content: "";
        color: var(--accent-text-color);
      }
    }

    &.error {
      border-color: var(--clickgui-selection-chip-remove-color);
      background-color: var(--clickgui-selection-chip-remove-background-color);
      color: var(--clickgui-selection-chip-remove-color);
    }
  }
</style>
