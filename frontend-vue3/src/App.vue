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
      <div class="search-bar">
        <input
          v-model="searchKeyword"
          placeholder="按书名/作者搜索..."
          @keyup.enter="handleSearch"
          class="search-input"
        />
        <button type="button" @click="handleSearch" class="search-btn">
          搜索
        </button>
        <button type="button" @click="resetSearch" class="secondary reset-btn">
          重置
        </button>
      </div>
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
          <tr v-if="books.length === 0">
            <td colspan="6" class="no-data">暂无图书数据</td>
          </tr>
        </tbody>
      </table>
      <div class="pagination" v-if="totalElements > 0">
        <span class="page-info">
          共 {{ totalElements }} 条记录，第 {{ currentPage }} / {{ totalPages }} 页
        </span>
        <div class="page-buttons">
          <button
            class="secondary"
            :disabled="currentPage <= 1"
            @click="goToPage(currentPage - 1)"
          >
            上一页
          </button>
          <button
            class="secondary"
            v-for="page in visiblePages"
            :key="page"
            :class="{ active: page === currentPage }"
            @click="goToPage(page)"
          >
            {{ page }}
          </button>
          <button
            class="secondary"
            :disabled="currentPage >= totalPages"
            @click="goToPage(currentPage + 1)"
          >
            下一页
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue";

const API_BASE = "http://localhost:8080/api/books";
const PAGE_SIZE = 5;

const books = ref([]);
const errorMsg = ref("");
const searchKeyword = ref("");
const currentPage = ref(1);
const totalPages = ref(1);
const totalElements = ref(0);
const pageSize = ref(PAGE_SIZE);

const form = reactive({
  id: null,
  title: "",
  author: "",
  publishYear: "",
  isbn: "",
});

const visiblePages = computed(() => {
  const pages = [];
  const start = Math.max(1, currentPage.value - 2);
  const end = Math.min(totalPages.value, start + 4);
  for (let i = start; i <= end; i++) {
    pages.push(i);
  }
  return pages;
});

async function loadBooks() {
  let url = `${API_BASE}?page=${currentPage.value}&size=${pageSize.value}`;
  if (searchKeyword.value.trim()) {
    url += `&keyword=${encodeURIComponent(searchKeyword.value.trim())}`;
  }
  
  const res = await fetch(url);
  const data = await res.json();
  
  if (data.content) {
    books.value = data.content;
    totalPages.value = data.totalPages;
    totalElements.value = data.totalElements;
  } else {
    books.value = data;
    totalPages.value = 1;
    totalElements.value = data.length;
  }
}

function handleSearch() {
  currentPage.value = 1;
  loadBooks();
}

function resetSearch() {
  searchKeyword.value = "";
  currentPage.value = 1;
  loadBooks();
}

function goToPage(page) {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page;
    loadBooks();
  }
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
  searchKeyword.value = "";
  currentPage.value = 1;
  await loadBooks();
}

async function deleteBook(id) {
  const res = await fetch(`${API_BASE}/${id}`, { method: "DELETE" });
  if (res.ok) {
    await loadBooks();
    if (books.value.length === 0 && currentPage.value > 1) {
      currentPage.value -= 1;
      await loadBooks();
    }
  }
}

onMounted(loadBooks);
</script>
