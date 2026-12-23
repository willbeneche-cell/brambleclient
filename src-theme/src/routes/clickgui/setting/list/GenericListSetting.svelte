<script lang="ts">
    import {createEventDispatcher} from "svelte";
    import {slide} from "svelte/transition";
    import type {ListSetting, ModuleSetting, NamedItem} from "../../../../integration/types";
    import {convertToSpacedString, spaceSeperatedNames} from "../../../../theme/theme_config";
    import ExpandArrow from "../common/ExpandArrow.svelte";
    import {setItem} from "../../../../integration/persistent_storage";
    import ListItem from "./ListItem.svelte";
    import SearchableList from "./SearchableList.svelte";
    import {motion} from "../../../../util/motion";

    export let setting: ModuleSetting;
    export let path: string;
    export let items: NamedItem[];

    const cSetting = setting as ListSetting;
    const thisPath = `${path}.${cSetting.name}`;

    const dispatch = createEventDispatcher();
    let expanded = localStorage.getItem(thisPath) === "true";

    $: setItem(thisPath, expanded.toString());

    function handleItemToggle(e: CustomEvent<{ value: string, enabled: boolean }>) {
        if (e.detail.enabled) {
            cSetting.value = [...cSetting.value, e.detail.value];
        } else {
            cSetting.value = cSetting.value.filter(b => b !== e.detail.value);
        }

        setting = {...cSetting};
        dispatch("change");
    }
</script>

<div class="setting">
    <!-- svelte-ignore a11y-no-static-element-interactions -->
    <div class="head" on:contextmenu|preventDefault={() => expanded = !expanded}>
        <div class="name">{$spaceSeperatedNames ? convertToSpacedString(cSetting.name) : cSetting.name}</div>
        <ExpandArrow bind:expanded cover label={$spaceSeperatedNames ? convertToSpacedString(cSetting.name) : cSetting.name}/>
    </div>
    {#if expanded}
        <div in:slide={{duration: motion(150), axis: "y"}} out:slide={{duration: motion(120), axis: "y"}}>
            <SearchableList {items} let:item>
                <ListItem value={item.value} name={item.name} icon={item.icon}
                          enabled={cSetting.value.includes(item.value)} on:toggle={handleItemToggle} />
            </SearchableList>
        </div>
    {/if}
</div>

<style lang="scss">
  @use "../../setting-layout" as *;

  .setting {
    padding: 5px 0;
  }

  .head {
    @include group-head;
  }

  .name {
    @include group-title;
  }
</style>
