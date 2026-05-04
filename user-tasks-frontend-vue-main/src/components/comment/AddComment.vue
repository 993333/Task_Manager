<script>
import http from "../../http-common";

export default {
  name: 'addComment',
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
      comment: {
        userId: Number(this.userId),
        taskId: Number(this.taskId),
        content: '',
      },
      isSubmitting: false,
      error: null,
      successMessage: null
    }
  },
  computed: {
    isFormValid() {
      return this.comment.content.trim().length > 0
    }
  },
  methods: {
    resetForm() {
      this.comment.content = ''
      this.error = null
      setTimeout(() => {
        this.successMessage = null
      }, 3000)
    },

    async submitComment() {
      if (!this.isFormValid) {
        this.error = 'Заполните все обязательные поля'
        return
      }

      this.isSubmitting = true
      this.error = null
      this.successMessage = null

      try {
        const response = await http.post('/addComment', this.comment)

        console.log('Комментарий создан:', response.data)
        this.successMessage = 'Комментарий успешно добавлен!'
        this.$emit('comment-added', response.data)
        this.resetForm()

      } catch (error) {
        console.error('Ошибка при создании комментария:', error)
        if (error.response) {
          this.error = `Ошибка сервера: ${error.response.status}`
        } else if (error.request) {
          this.error = 'Сервер недоступен. Проверьте подключение.'
        } else {
          this.error = 'Ошибка при отправке комментария'
        }
      } finally {
        this.isSubmitting = false
      }
    }
  }
}
</script>

<template>
  <div class="add-comment">
    <h3>Добавить комментарий</h3>
    <form @submit.prevent="submitComment" class="comment-form">
      <div class="form-group mb-2">
        <label for="content">Текст комментария:</label>
        <textarea
            id="content"
            v-model="comment.content"
            required
            placeholder="Напишите ваш комментарий..."
            rows="4"
            class="form-control"
        ></textarea>
      </div>
      <button
          type="submit"
          class="btn btn-primary submit-btn"
          :disabled="!isFormValid || isSubmitting">
        {{ isSubmitting ? 'Отправка...' : 'Отправить комментарий' }}
      </button>
      <div v-if="error" class="text-danger mt-2">
        {{ error }}
      </div>
      <div v-if="successMessage" class="text-success mt-2">
        {{ successMessage }}
      </div>
    </form>
  </div>
</template>