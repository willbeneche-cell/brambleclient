<script lang="ts">
    import type {FileSetting, ModuleSetting} from "../../../integration/types";
    import {convertToSpacedString, spaceSeperatedNames} from "../../../theme/theme_config";
    import {browsePath, openFileDialog} from "../../../integration/rest";
    import {createEventDispatcher} from "svelte";

    export let setting: ModuleSetting;

    const cSetting = setting as FileSetting;

    let selecting = false;

    const dispatch = createEventDispatcher();

    function handleChange() {
        setting = {...cSetting};
        dispatch("change");
    }

    async function selectFile() {
        if (selecting) {
            return;
        }

        selecting = true;

        let file = await openFileDialog({
            mode: cSetting.dialogMode,
            supportedExtensions: cSetting.supportedExtensions
        });

        selecting = false;
        if (file.file !== undefined) {
            cSetting.value = file.file;
            handleChange();
        }
    }

    function resetFile() {
        cSetting.value = '';
        handleChange();
    }
</script>

<div class="setting">
    <div class="name">{$spaceSeperatedNames ? convertToSpacedString(cSetting.name) : cSetting.name}</div>

    <div class="body">
        <button type="button" class="button-select" on:click={selectFile}>{cSetting.value === "" ? "<empty>" : cSetting.value}</button>

        {#if cSetting.value !== ""}
            <button type="button" class="button-action" title="Reset" aria-label="Reset file" on:click={resetFile}>
                <img class="icon" src="img/clickgui/icon-reset.svg" alt="" />
            </button>

            <button type="button" class="button-action" title="Open" aria-label="Open file" on:click={() => browsePath(cSetting.value)}>
                <img class="icon" src="img/clickgui/icon-open-file.svg" alt="" />
            </button>
        {/if}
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

  .body {
    display: flex;
    column-gap: 5px;
    min-width: 0;
  }

  .button-action {
    @include button;
    flex: 0 0 auto;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 34px;
    padding: 0;

    .icon {
      height: 14px;
    }
  }

  .button-select {
    @include field;
    overflow: hidden;
    text-align: left;
    text-overflow: ellipsis;
    white-space: nowrap;
    direction: rtl;
    cursor: pointer;
  }
</style>
