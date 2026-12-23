<script lang="ts">
    import type {ListSetting, ModuleSetting} from "../../../../integration/types";
    import {convertToSpacedString, spaceSeperatedNames} from "../../../../theme/theme_config";
    import {createEventDispatcher} from "svelte";
    import SettingButton from "../common/SettingButton.svelte";
    import RemovableItem from "../common/RemovableItem.svelte";

    export let setting: ModuleSetting;

    const cSetting = setting as ListSetting;

    const dispatch = createEventDispatcher();

    function handleChange() {
        setting = {...cSetting};
        dispatch("change");
    }

    function removeValueIndex(index: number) {
        cSetting.value.splice(index, 1);
        cSetting.value = cSetting.value;
        handleChange();
    }

    function addValueIndex() {
        cSetting.value = ["", ...cSetting.value];
        handleChange();
    }
</script>

<div class="setting">
    <div class="name">{$spaceSeperatedNames ? convertToSpacedString(cSetting.name) : cSetting.name}</div>
    <div class="inputs">
        <SettingButton value="Add value" on:click={addValueIndex} />
        {#each cSetting.value as _, index}
            <RemovableItem on:remove={() => removeValueIndex(index)}>
                <input type="text" class="value" spellcheck="false" placeholder={setting.name}
                           aria-label="{$spaceSeperatedNames ? convertToSpacedString(cSetting.name) : cSetting.name} {index + 1}" bind:value={cSetting.value[index]}
                       on:input={handleChange}>
            </RemovableItem>
        {/each}
    </div>
</div>

<style lang="scss">
  @use "../../setting-layout" as *;

  .setting {
    @include labelled-control;
    align-items: start;
  }

  .name {
    @include label;
    padding-top: 6px;
  }

  .inputs {
    display: flex;
    flex-direction: column;
    row-gap: 5px;
    min-width: 0;
  }

  .value {
    @include field;
  }
</style>
