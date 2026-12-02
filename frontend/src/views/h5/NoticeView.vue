<template>
  <div class="page">
    <van-nav-bar title="公告" left-arrow @click-left="$router.back()" />
    <van-empty v-if="!notices.length" description="暂无公告" />
    <div v-for="n in notices" :key="n.id" class="notice">
      <div class="notice-title">{{ n.title }}</div>
      <div class="notice-content">{{ n.content }}</div>
      <div class="notice-time">{{ n.createTime ? n.createTime.replace('T', ' ').slice(0, 16) : '' }}</div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { publicNotices } from '../../api/flow'

const notices = ref([])

onMounted(async () => {
  notices.value = await publicNotices()
})
</script>

<style scoped>
.notice { margin: 12px; padding: 12px 16px; background: #fff; border-radius: 8px; }
.notice-title { font-weight: 600; }
.notice-content { color: #646566; font-size: 14px; margin-top: 6px; white-space: pre-wrap; }
.notice-time { color: #969799; font-size: 12px; margin-top: 6px; }
</style>
