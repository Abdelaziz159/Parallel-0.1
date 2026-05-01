# Parallel Computing Course Project
## Multi-Threading + Spring Batch ETL

---

## 🧠 فكرة المشروع

المشروع مقسم لجزئين:

| الجزء | التقنية | الفكرة |
|-------|---------|--------|
| Part 1 | Multi-Threading (Java) | معالجة ملف CSV ضخم بالتوازي |
| Part 2 | Spring Batch (Spring Boot) | ETL Pipeline لتحميل بيانات في Database |

---

## 📁 هيكل المشروع

```
parallel-project/
├── multithreading-file-processor/     ← Part 1: Multi-Threading
│   └── src/main/java/com/parallel/multithreading/
│       ├── model/
│       │   └── Student.java           ← Data model
│       ├── processor/
│       │   └── FileChunkProcessor.java← Thread task (Callable)
│       ├── service/
│       │   ├── CsvGeneratorService.java← ينشئ ملف CSV كبير للتجربة
│       │   └── StatisticsService.java  ← يحلل النتائج
│       └── main/
│           └── ParallelFileProcessor.java ← Main class
│
└── spring-batch-etl/                  ← Part 2: Spring Batch
    └── src/main/java/com/parallel/batch/
        ├── config/
        │   └── BatchConfig.java        ← Job, Step, Reader, Writer
        ├── model/
        │   ├── Student.java            ← JPA Entity
        │   └── StudentCsvDto.java      ← CSV DTO
        ├── processor/
        │   └── StudentProcessor.java   ← Transform step
        ├── service/
        │   ├── StudentRepository.java  ← Database queries
        │   └── ReportService.java      ← Final report
        └── SpringBatchEtlApplication.java ← Main Spring Boot app
```

---

## ⚙️ Part 1: Multi-Threading للملفات الكبيرة

### المشكلة
ملف CSV فيه 10,000 سجل (أو مليون!) — thread واحد بيقرأه ببطء.

### الحل: تقسيم الملف على Threads

```
الملف (10,000 سطر)
       │
       ├── Thread-1 → يقرأ السطور 1    → 2,500
       ├── Thread-2 → يقرأ السطور 2,501 → 5,000
       ├── Thread-3 → يقرأ السطور 5,001 → 7,500
       └── Thread-4 → يقرأ السطور 7,501 → 10,000
                           ↓
                    كل Thread بيشتغل بالتوازي
                           ↓
                    بنجمع النتائج في الآخر
```

### Concepts المستخدمة

```java
// 1. ExecutorService - إدارة Thread Pool
ExecutorService executor = Executors.newFixedThreadPool(NUM_THREADS);

// 2. Callable<T> - Thread بيرجع نتيجة
class FileChunkProcessor implements Callable<List<Student>> {
    public List<Student> call() throws Exception {
        // This runs in a separate thread
        // Returns the processed students
    }
}

// 3. Future<T> - نتيجة الـ Thread اللامتزامنة
Future<List<Student>> future = executor.submit(task);

// 4. future.get() - بيستنى الـ Thread يخلص ويجيب النتيجة
List<Student> result = future.get();
```

### ليه أسرع من Thread واحد؟

```
Thread واحد:    [■■■■■■■■■■■■■■■■] → 800ms
4 Threads:      [■■■■]
                [■■■■]              → ~220ms
                [■■■■]
                [■■■■]
```

---

## 🌱 Part 2: Spring Batch ETL Pipeline

### إيه هو ETL؟

```
E = Extract  → استخرج البيانات من المصدر (CSV File)
T = Transform → نظف وحول البيانات (Validate, Enrich)
L = Load     → احمل البيانات للوجهة (Database)
```

### Spring Batch Architecture

```
Job
└── Step (ETL Step)
    ├── ItemReader   → EXTRACT: يقرأ من CSV
    │   └── FlatFileItemReader
    ├── ItemProcessor→ TRANSFORM: يتحقق ويُثري البيانات
    │   └── StudentProcessor
    └── ItemWriter   → LOAD: يحفظ في Database
        └── JdbcBatchItemWriter
```

### Chunk-Oriented Processing

```
بدل ما تعالج record بـ record (بطيء):
[R][R][R][R][R][R][R][R][R][R] → 10 transactions

Spring Batch بيعمل chunk(5):
[R R R R R] → 1 transaction  ← أسرع!
[R R R R R] → 1 transaction
```

### Parallel Chunks

```java
// TaskExecutor بيشغل الـ chunks بـ threads متوازية!
@Bean
public TaskExecutor parallelTaskExecutor() {
    SimpleAsyncTaskExecutor executor = new SimpleAsyncTaskExecutor();
    executor.setConcurrencyLimit(4); // 4 chunks في نفس الوقت
    return executor;
}
```

### Transform Step - البيزنس لوجيك

```java
@Override
public Student process(StudentCsvDto csv) {
    // 1. Validate
    if (grade is invalid) return null; // SKIP

    // 2. Convert types
    double grade = Double.parseDouble(csv.getGrade());

    // 3. Enrich
    student.setGradeCategory(categorize(grade));

    // 4. Normalize
    student.setEmail(email.toLowerCase());

    return student;
}
```

---

## 🔄 مقارنة Multi-Threading vs Spring Batch

| | Multi-Threading | Spring Batch |
|--|----------------|-------------|
| **متى تستخدمه** | معالجة ملفات / computations | ETL / data pipelines |
| **الـ Framework** | Java Standard | Spring Framework |
| **الـ Parallelism** | Manual threads / ExecutorService | TaskExecutor + Partitioning |
| **Error Handling** | Try-catch | Built-in Skip/Retry Policy |
| **Progress Tracking** | Manual | JobRepository (automatic) |
| **Restart** | Manual | Built-in (يكمل من حيث وقف) |
| **Database** | Manual JDBC | Built-in Writers |

---

## 🚀 تشغيل المشروع

### Part 1: Multi-Threading
```bash
cd multithreading-file-processor
mvn compile
mvn exec:java -Dexec.mainClass="com.parallel.multithreading.main.ParallelFileProcessor"
```

### Part 2: Spring Batch
```bash
cd spring-batch-etl
mvn spring-boot:run
```

---

## 📊 الـ Output المتوقع

### Part 1
```
[Thread-1] Starting: processing lines 1 to 2500
[Thread-2] Starting: processing lines 2501 to 5000
[Thread-3] Starting: processing lines 5001 to 7500
[Thread-4] Starting: processing lines 7501 to 10001
[Thread-2] Done: processed 2499 students
[Thread-1] Done: processed 2500 students
...
Total time with 4 threads: 180ms

========================================
         ANALYSIS RESULTS
========================================
Total Students Processed: 10000
Average Grade: 65.23
Top Student: Ahmed_5234 (99.8)
```

### Part 2
```
[TRANSFORM] Processing: StudentCsvDto{id=1, name='Ahmed_Ali', grade='85.5'}
[TRANSFORM] Processed: Student{id=1, name='Ahmed Ali', grade=85.5, category='B - Very Good'}
[TRANSFORM] SKIPPED invalid grade: Karim_Nour -> INVALID_GRADE

╔══════════════════════════════════════╗
║     SPRING BATCH ETL - FINAL REPORT  ║
╚══════════════════════════════════════╝
Total Records Loaded: 19
✅ Passed Students: 14
❌ Failed Students: 5

Grade Distribution:
   A - Excellent → 4 students
   B - Very Good → 5 students
   ...
```

---

## 💡 Key Takeaways

1. **Multi-Threading** = بنقسم الـ work يدوياً على threads باستخدام `ExecutorService` و `Callable`

2. **Spring Batch** = Framework جاهز يعمل الـ Parallelism أوتوماتيك مع features زي Retry, Skip, Restart

3. **Parallelism المفهوم** = بدل ما task واحد يشتغل على كل الـ data، بنقسم الـ data ونشغل tasks متوازية

4. **الفرق** = Multi-threading بتتحكم فيه إنت، Spring Batch بيديره الـ Framework
