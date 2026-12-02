<template>
  <div class="lamp" :style="{ fontSize: size }" aria-hidden="true">
    <span class="lamp-cord" />
    <span class="lamp-shade" />
    <span class="lamp-cone" />
    <span class="lamp-bulb" />
  </div>
</template>

<script setup>
defineProps({ size: { type: String, default: '64px' } })
</script>