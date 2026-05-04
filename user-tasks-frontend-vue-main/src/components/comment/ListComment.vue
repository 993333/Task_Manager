<script>
import http from "../../http-common";

export default {
  name: "commentList",
  props: {
    taskId: {
      type: Number,
      required: true
    },
    userId: {
      type: Number,
      required: true
    }
  },
  data() {
    return {
      comments: [],
      loading: false,
      error: null,
      editingCommentId: null,
      editingContent: '',
      isUpdating: false,
      updateError: null,
      deletingCommentId: null,
      isDeleting: false,
      deleteError: null
    }
  },
  methods: {
    async fetchComments() {
      this.loading = true
      this.error = null
      try {
        const response = await http.get(`/comments/task/${this.taskId}`)
        this.comments = response.data
      } catch (error) {
        this.error = 'Ошибка при загрузке комментариев'
        console.error('Ошибка:', error)
      } finally {
        this.loading = false
      }
    },

    formatDate(timestamp) {
      if (!timestamp) return ''
      const date = new Date(timestamp)
      return date.toLocaleString('ru-RU', {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
      })
    },

    startEditing(comment) {
      this.editingCommentId = comment.id
      this.editingContent = comment.content
      this.updateError = null
    },

    cancelEditing() {
      this.editingCommentId = null
      this.editingContent = ''
      this.updateError = null
    },

    async saveEdit(comment) {
      if (!this.editingContent.trim()) {
        this.updateError = 'Комментарий не может быть пустым'
        return
      }
      this.isUpdating = true
      this.updateError = null
      try {
        const updatedComment = {
          content: this.editingContent,
        }

        const response = await http.post(`/updateComment/${comment.id}`, updatedComment)

        const index = this.comments.findIndex(c => c.id === comment.id)
        if (index !== -1) {
          this.comments[index] = response.data
        }
        this.cancelEditing()
      } catch (error) {
        this.updateError = 'Ошибка при обновлении комментария'
      } finally {
        this.isUpdating = false
      }
    },

    confirmDelete(commentId) {
      if (confirm('Удалить комментарий?')) {
        this.deleteComment(commentId)
      }
    },

    async deleteComment(commentId) {
      this.isDeleting = true
      this.deletingCommentId = commentId
      try {
        await http.post(`/deleteComment/${commentId}`)
        this.comments = this.comments.filter(comment => comment.id !== commentId)
      } catch (error) {
        console.error('Ошибка при удалении:', error)
      } finally {
        this.isDeleting = false
        this.deletingCommentId = null
      }
    },

    canModify(comment) {
      return comment.userId === this.userId
    }
  },

  created() {
    this.fetchComments()
  }
}
</script>

<template>
  <div class="comment-list mt-4">
    <div v-if="loading" class="text-primary">Загрузка комментариев...</div>
    <div v-else-if="error" class="text-danger">{{ error }}</div>

    <div v-else-if="comments.length === 0" class="text-muted mb-3">
      Комментарии отсутствуют
    </div>

    <div v-else>
      <div v-for="comment in comments" :key="comment.id" class="card mb-3">
        <div class="card-body">
          <div v-if="editingCommentId !== comment.id">
            <div class="d-flex justify-content-between text-muted small mb-2">
              <span class="user-id">Пользователь {{ comment.userId }}</span>
              <span class="timestamp">{{ formatDate(comment.timestamp) }}</span>
            </div>
            <p class="card-text">{{ comment.content }}</p>

            <div v-if="canModify(comment)" class="mt-2">
              <button @click="startEditing(comment)" class="btn btn-sm btn-outline-primary me-2">Редактировать</button>
              <button @click="confirmDelete(comment.id)" class="btn btn-sm btn-outline-danger" :disabled="isDeleting && deletingCommentId === comment.id">Удалить</button>
            </div>
          </div>

          <div v-else class="edit-mode">
            <textarea v-model="editingContent" rows="3" class="form-control mb-2"></textarea>
            <div v-if="updateError" class="text-danger small mb-2">{{ updateError }}</div>
            <div class="edit-actions">
              <button @click="saveEdit(comment)" :disabled="isUpdating" class="btn btn-sm btn-success me-2">Сохранить</button>
              <button @click="cancelEditing" :disabled="isUpdating" class="btn btn-sm btn-secondary">Отмена</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>