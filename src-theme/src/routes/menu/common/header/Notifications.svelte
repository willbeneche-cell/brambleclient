<script lang="ts">
    import {fly} from "svelte/transition";
    import {notification, type TNotification} from "./notification_store";
    import {onMount, tick} from "svelte";
    import {motion} from "../../../../util/motion";

    let current: TNotification | null = null;
    let pending: TNotification | null = null;
    let visible = false;
    let leaving = false;
    let mounted = false;
    let dismissTimeout: ReturnType<typeof setTimeout> | undefined;

    function showPending() {
        if (!mounted) {
            return;
        }

        current = pending;
        pending = null;
        leaving = false;
        visible = current !== null;
    }

    async function hideCurrent() {
        clearTimeout(dismissTimeout);
        if (leaving || !current) {
            return;
        }

        leaving = true;
        await tick();
        if (mounted) {
            visible = false;
        }
    }

    function scheduleDismiss() {
        if (!mounted || leaving || !visible || !current) {
            return;
        }

        dismissTimeout = setTimeout(hideCurrent, (current.delay ?? 3) * 1000);
    }

    onMount(() => {
        mounted = true;
        const unsubscribe = notification.subscribe((value) => {
            if (!value) {
                return;
            }

            pending = {...value};
            notification.set(null);

            if (current) {
                hideCurrent();
            } else {
                showPending();
            }
        });

        return () => {
            mounted = false;
            unsubscribe();
            clearTimeout(dismissTimeout);
        };
    });
</script>

<div class="notifications">
    {#if visible && current}
        <div class="notification glass"
             transition:fly|global={{duration: motion(180), y: -10}}
             on:introend={scheduleDismiss}
             on:outroend={showPending}>
            <div class="icon" class:error={current.error}>
                <img src="img/hud/notification/icon-info.svg" alt="info">
            </div>
            <div class="title">{current.title}</div>
            <div class="message">{current.message}</div>
        </div>
    {/if}
</div>

<style lang="scss">
  .notifications {
    position: relative;
    flex: 0 1 420px;
    min-width: 0;
  }

  .notification {
    position: relative;
    z-index: 1001;
    display: grid;
    grid-template-areas:
        "a b"
        "a c";
    grid-template-columns: max-content minmax(0, 1fr);
    column-gap: 14px;
    min-height: 80px;
    overflow: hidden;
    padding: 12px 18px 12px 14px;
    background-color: var(--glass-popup-color);

    .title, .message {
      overflow-wrap: anywhere;
    }

    .title {
      grid-area: b;
      align-self: end;
      color: var(--menu-text-color);
      font-size: 18px;
      font-weight: 600;
    }

    .message {
      grid-area: c;
      align-self: start;
      color: var(--menu-text-dimmed-color);
      font-size: 16px;
      font-weight: 500;
    }

    .icon {
      grid-area: a;
      align-self: center;
      display: flex;
      align-items: center;
      justify-content: center;
      width: 50px;
      height: 50px;
      border-radius: 8px;
      background-color: var(--menu-header-notification-icon-background-color);

      &.error {
        background-color: var(--menu-header-notification-icon-error-background-color);
      }

      img {
        filter: var(--icon-filter);
      }
    }
  }
</style>
