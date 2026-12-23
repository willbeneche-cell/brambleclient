<script lang="ts">
    import ToolTip from "../../ToolTip.svelte";
    import {
        directLoginToCrackedAccount,
        getAccounts,
        getSession,
        loginToAccount,
        openScreen,
        randomUsername
    } from "../../../../../integration/rest";
    import {onMount} from "svelte";
    import {listen} from "../../../../../integration/ws";
    import {location} from "svelte-spa-router";
    import {fade, fly} from "svelte/transition";
    import type {Account} from "../../../../../integration/types";
    import Avatar from "./Avatar.svelte";
    import {notification} from "../notification_store";
    import RippleLoader from "../../RippleLoader.svelte";
    import {isLoggingIn} from "../../../altmanager/altmanager_store";
    import {escapeLayer} from "../../../../../integration/escape";
    import {motion} from "../../../../../util/motion";

    const motionDuration = motion(140);

    let username = "";
    let service = "";
    let avatar = "";
    let online = true;

    let expanded = false;
    let accountElement: HTMLElement;
    let headerElement: HTMLElement;

    let searchQuery = "";
    let accounts: Account[] = [];

    $: renderedAccounts = accounts.filter(a => a.username.toLowerCase().includes(searchQuery.toLowerCase()) || searchQuery === "");

    $: inAccountManager = $location === "/altmanager";

    async function refreshSession() {
        const session = await getSession();
        username = session.username;
        service = session.service;
        avatar = session.avatar;
        online = session.online;
    }

    async function refreshAccounts() {
        accounts = await getAccounts();
    }

    onMount(async () => {
        await refreshSession();
        await refreshAccounts();
    });

    listen("session", async () => {
        await refreshSession();
    });

    listen("accountManagerRemoval", async () => {
        await refreshAccounts();
    });

    listen("accountManagerAddition", async () => {
        await refreshAccounts();
    });

    function handleWindowClick(e: MouseEvent) {
        if (!accountElement.contains(e.target as Node)) {
            expanded = false;
            searchQuery = "";
        }
    }

    function handleSelectClick(e: MouseEvent) {
        if (!expanded) {
            // Prevent icon buttons from opening quick switcher
            expanded = !(e.target as HTMLElement).closest(".icon-button");
        } else {
            expanded = !headerElement.contains(e.target as Node);
        }

        if (!expanded) {
            searchQuery = "";
        }
    }

    const layer = escapeLayer(() => {
        expanded = false;
        searchQuery = "";
    });
    $: layer.setOpen(expanded);

    async function login(account: Account) {
        notification.set({
            title: "AltManager",
            message: "Logging in...",
            error: false
        });

        await loginToAccount(account.id);
    }

    async function loginWithRandomUsername() {
        const username = await randomUsername();
        await directLoginToCrackedAccount(username, false);
    }
</script>

<svelte:window on:click={handleWindowClick}/>

<!-- svelte-ignore a11y-click-events-have-key-events -->
<!-- svelte-ignore a11y-no-static-element-interactions -->
<div class="account" class:expanded bind:this={accountElement} on:click={handleSelectClick}>
    <div class="header glass" bind:this={headerElement}>
        <!-- Covers the header. Its click is handled along with the ones on the rest of the account. -->
        <button type="button" class="switch-account" aria-label="Switch account" aria-expanded={expanded}></button>
        {#if $isLoggingIn}
            <div class="avatar-wrapper" transition:fade={{ duration: motionDuration }}>
                <RippleLoader size={68} />
            </div>
        {:else}
            <div class="avatar-wrapper">
                <object data={avatar} type="image/png" class="avatar" aria-label="avatar" in:fade={{ duration: motionDuration }}>
                    <img src="img/steve.png" alt=avatar class="avatar">
                </object>
            </div>
        {/if}
        <div class="username">{username}</div>
        <div class="account-type">
            {#if online}
                <span class="online">{service}</span>
            {:else}
                <span class="offline">{service}</span>
            {/if}
        </div>
        <div class="buttons">
            <button class="icon-button" type="button" aria-label="Random username" on:click={loginWithRandomUsername}>
                <ToolTip text="Random username"/>

                <img class="icon" src="img/menu/account/icon-random.svg" alt="">
            </button>
            <button class="icon-button" disabled={inAccountManager} type="button" aria-label="Change account"
                    on:click={() => openScreen("altmanager")}>
                <ToolTip text="Change account"/>

                <img class="icon" src="img/menu/icon-pen.svg" alt="">
            </button>
        </div>
    </div>

    {#if expanded}
        <div class="quick-switcher glass" transition:fly|global={{ duration: motionDuration, y: -6 }}>
            <label class="account-search">
                <img src="img/menu/icon-search.svg" alt="">
                <!-- svelte-ignore a11y_autofocus -->
                <input type="text" autofocus placeholder="Search accounts" aria-label="Search accounts" spellcheck="false" bind:value={searchQuery}>
            </label>

            {#if accounts.length > 0}
                {#if renderedAccounts.length > 0}
                    <div class="account-list">
                        {#each renderedAccounts as a}
                            <button type="button" on:click={() => login(a)} class="account-item"
                                    aria-current={a.username === username ? "true" : undefined}>
                                <Avatar url={a.avatar}/>
                                <span class="username">{a.username}</span>
                                <span class="type">{a.type}</span>
                            </button>
                        {/each}
                    </div>
                {:else}
                    <div class="placeholder">No results</div>
                {/if}
            {:else}
                <div class="placeholder">Account list is empty</div>
            {/if}
        </div>
    {/if}
</div>

<style lang="scss">
  .account {
    position: relative;
    width: 380px;
  }

  .header {
    position: relative;
    display: grid;
    grid-template-areas:
        "a b c"
        "a d c";
    grid-template-columns: max-content minmax(0, 1fr) max-content;
    align-items: center;
    column-gap: 14px;
    height: 80px;
    padding: 0 14px;
    cursor: pointer;

    /* Lies above the button that covers the header, which still gets the clicks */
    > :not(.switch-account) {
      position: relative;
      pointer-events: none;
    }

    > .buttons {
      pointer-events: auto;
    }

    .avatar-wrapper {
      grid-area: a;
      position: relative;

      .avatar {
        display: block;
        height: 50px;
        width: 50px;
        border-radius: 8px;
      }
    }

    .username {
      grid-area: b;
      align-self: end;
      overflow: hidden;
      color: var(--menu-text-color);
      font-size: 20px;
      font-weight: 600;
      line-height: 1.3;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .account-type {
      grid-area: d;
      align-self: start;
      font-size: 16px;
      font-weight: 500;

      .online {
        color: var(--menu-account-premium-color);
      }

      .offline {
        color: var(--menu-text-color);
      }
    }

    .buttons {
      grid-area: c;
      display: flex;
      column-gap: 2px;
    }
  }

  .switch-account {
    position: absolute;
    inset: 0;
    border: none;
    border-radius: inherit;
    background-color: transparent;
    cursor: pointer;
    transition: background-color 120ms ease;

    &:hover {
      background-color: var(--menu-raised-color);
    }
  }

  .icon-button {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;
    height: 42px;
    width: 42px;
    border: none;
    border-radius: 8px;
    background-color: transparent;
    cursor: pointer;
    transition: background-color 120ms ease, transform 140ms var(--ease-out);

    .icon {
      width: 20px;
      height: 20px;
    }

    &:hover:not(:disabled) {
      background-color: var(--menu-hover-color);
    }

    &:active:not(:disabled) {
      background-color: var(--menu-pressed-color);
      transform: scale(0.97);
    }

    &:disabled {
      pointer-events: none;
      opacity: .5;
    }
  }

  .quick-switcher {
    position: absolute;
    top: calc(100% + 8px);
    z-index: 1000;
    width: 100%;
    padding: 8px;
    background-color: var(--glass-popup-color);
    box-shadow: var(--glass-popup-shadow);

    .placeholder {
      padding: 14px 12px;
      color: var(--menu-text-dimmed-color);
      font-size: 16px;
      font-weight: 500;
    }

    .account-search {
      display: flex;
      align-items: center;
      column-gap: 10px;
      height: 46px;
      margin-bottom: 8px;
      padding: 0 14px;
      border: solid 1px var(--control-border-color);
      border-radius: 8px;
      background-color: var(--menu-account-search-background-color);

      &:focus-within {
        border-color: var(--menu-account-search-border-color);
        box-shadow: 0 0 0 3px var(--accent-glow-color);
      }

      img {
        width: 18px;
        height: 18px;
      }

      input {
        flex: 1;
        min-width: 0;
        border: none;
        background-color: transparent;
        color: var(--menu-text-color);
        font-family: "Inter", sans-serif;
        font-size: 17px;

        &::placeholder {
          color: var(--menu-text-dimmed-color);
        }
      }
    }

    .account-list {
      max-height: 350px;
      overflow: hidden auto;
    }

    .account-item {
      position: relative;
      display: grid;
      grid-template-areas:
        "a b"
        "a c";
      grid-template-columns: max-content minmax(0, 1fr);
      column-gap: 12px;
      width: 100%;
      padding: 8px 12px;
      border: none;
      border-radius: 8px;
      background-color: transparent;
      color: var(--menu-text-dimmed-color);
      font-family: "Inter", sans-serif;
      font-size: 15px;
      text-align: left;
      cursor: pointer;
      transition: background-color 120ms ease;

      &:focus-visible {
        outline-offset: -2px;
      }

      .username {
        grid-area: b;
        align-self: end;
        overflow: hidden;
        color: var(--menu-text-color);
        font-size: 17px;
        font-weight: 600;
        text-overflow: ellipsis;
      }

      .type {
        grid-area: c;
      }

      &:hover {
        background-color: var(--surface-hover-color);
      }

      &[aria-current] {
        background-color: var(--accent-fill-color);

        &::before {
          content: "";
          position: absolute;
          top: 12px;
          bottom: 12px;
          left: 0;
          width: 3px;
          border-radius: 2px;
          background-color: var(--accent-color);
        }
      }
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .icon-button,
    .switch-account,
    .account-item {
      transition: none;
    }
  }
</style>
