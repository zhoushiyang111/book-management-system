<template>
  <div class="container">
    <h1>图书管理系统</h1>
    <p class="sub">Vue3 + Spring Boot（无数据库，内存存储）</p>

    <div class="card">
      <h2>{{ form.id ? "编辑图书" : "新增图书" }}</h2>
      <form @submit.prevent="submitForm" class="form">
        <input v-model="form.title" placeholder="书名" required />
        <input v-model="form.author" placeholder="作者" required />
        <input
          v-model.number="form.publishYear"
          type="number"
          placeholder="出版年份"
          min="0"
          required
        />
        <input v-model="form.isbn" placeholder="ISBN" required />
        <div class="buttons">
          <button type="submit">{{ form.id ? "保存修改" : "新增" }}</button>
          <button v-if="form.id" type="button" class="secondary" @click="resetForm">
            取消
          </button>
        </div>
      </form>
      <p v-if="errorMsg" class="error">{{ errorMsg }}</p>
    </div>

    <div class="card">
      <h2>图书列表</h2>
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>书名</th>
            <th>作者</th>
            <th>年份</th>
            <th>ISBN</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="book in books" :key="book.id">
            <td>{{ book.id }}</td>
            <td>{{ book.title }}</td>
            <td>{{ book.author }}</td>
            <td>{{ book.publishYear }}</td>
            <td>{{ book.isbn }}</td>
            <td class="actions">
              <button class="secondary" @click="editBook(book)">编辑</button>
              <button class="danger" @click="deleteBook(book.id)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";

const API_BASE = "http://localhost:8080/api/books";

const books = ref([]);
const errorMsg = ref("");

const form = reactive({
  id: null,
  title: "",
  author: "",
  publishYear: "",
  isbn: "",
});

async function loadBooks() {
  const res = await fetch(API_BASE);
  books.value = await res.json();
}

function resetForm() {
  form.id = null;
  form.title = "";
  form.author = "";
  form.publishYear = "";
  form.isbn = "";
  errorMsg.value = "";
}

function editBook(book) {
  form.id = book.id;
  form.title = book.title;
  form.author = book.author;
  form.publishYear = book.publishYear;
  form.isbn = book.isbn;
}

async function submitForm() {
  errorMsg.value = "";
  const payload = {
    title: form.title,
    author: form.author,
    publishYear: Number(form.publishYear),
    isbn: form.isbn,
  };

  const url = form.id ? `${API_BASE}/${form.id}` : API_BASE;
  const method = form.id ? "PUT" : "POST";

  const res = await fetch(url, {
    method,
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });

  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    errorMsg.value = err.message || "提交失败";
    return;
  }

  resetForm();
  await loadBooks();
}

async function deleteBook(id) {
  const res = await fetch(`${API_BASE}/${id}`, { method: "DELETE" });
  if (res.ok) {
    await loadBooks();
  }
}

onMounted(loadBooks);
</script>
