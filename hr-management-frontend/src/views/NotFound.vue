<template>
  <div class="not-found">
    <div class="content">
      <h1>404</h1>
      <p>页面不存在</p>
      <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
    </div>
  </div>
</template>

<style scoped>
.not-found {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #f5f7fa;
}
.content {
  text-align: center;
}
.content h1 {
  font-size: 120px;
  color: #409EFF;
  margin: 0;
  line-height: 1;
}
.content p {
  font-size: 24px;
  color: #909399;
  margin: 20px 0 30px;
}
</style>
