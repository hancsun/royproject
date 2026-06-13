# Docker DevOps - Spring Commerce

Jenkins + SVN + Apache + Tomcat 기반 CI/CD 환경 + Spring 커머스 샘플 웹앱

---

## 프로젝트 구조

```
docker-devops-project/
├── docker-compose.yml          # 전체 서비스 정의
├── Jenkinsfile                 # CI/CD 파이프라인
│
├── jenkins/                    # Jenkins 컨테이너
│   ├── Dockerfile
│   └── plugins.txt
│
├── svn/                        # SVN 소스 저장소
│   ├── Dockerfile
│   └── entrypoint.sh
│
├── apache/                     # Apache HTTP 서버
│   ├── Dockerfile
│   └── httpd-vhost.conf
│
├── tomcat/                     # Tomcat WAS
│   └── Dockerfile
│
├── spring-commerce/            # Spring Boot 커머스 앱 (WAR)
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/commerce/
│       │   ├── CommerceApplication.java
│       │   ├── model/          # Product, CartItem
│       │   ├── repository/     # JPA Repository
│       │   ├── service/        # 비즈니스 로직
│       │   └── controller/     # REST API
│       └── main/resources/
│           ├── application.properties
│           └── data.sql        # 샘플 상품 데이터
│
├── web-static/                 # Apache로 서비스되는 정적 파일
│   ├── index.html
│   ├── cart.html
│   ├── css/style.css
│   └── js/app.js
│
└── jenkins-scripts/            # 빌드/배포 셸 스크립트
    ├── build.sh                # Maven 빌드
    ├── deploy.sh               # 산출물 배포
    └── init-svn.sh             # SVN 초기 커밋
```

---

## 서비스 포트

| 서비스  | 컨테이너 포트 | 외부 포트 | 설명                        |
|---------|--------------|----------|-----------------------------|
| Jenkins | 8080         | **9090** | CI/CD 웹 UI                 |
| SVN     | 3690         | **3690** | svn:// 프로토콜              |
| Apache  | 80           | **8090** | 쇼핑몰 (정적 + API 프록시)   |
| Tomcat  | 8080         | **8888** | Spring WAR 직접 접속         |

---

## 아키텍처

```
브라우저 → http://localhost:8090
              │
              ▼
         [Apache :80]
          ├── / → htdocs (정적 HTML/CSS/JS)
          └── /api/* → ProxyPass → [Tomcat :8080/commerce/api/*]
                                         │
                                    Spring REST API
                                    H2 in-memory DB

[Jenkins :8080]
  └── SVN Checkout (svn://svn/commerce/trunk)
       └── build.sh (mvn clean package)
            └── deploy.sh
                 ├── commerce.war → 공유볼륨 → Tomcat webapps
                 └── web-static/  → 공유볼륨 → Apache htdocs
```

---

## 빠른 시작

### 1. Docker 서비스 시작

```bash
cd docker-devops-project
docker-compose up -d --build
```

### 2. 서비스 상태 확인

```bash
docker-compose ps
docker-compose logs -f
```

### 3. SVN에 소스 초기 커밋

SVN 컨테이너가 완전히 시작된 후 (약 10초 대기):

```bash
# Jenkins 컨테이너 내부에서 실행 (권장)
docker exec -it jenkins bash /opt/scripts/init-svn.sh
```

또는 로컬에서 (svn 클라이언트 필요):
```bash
bash jenkins-scripts/init-svn.sh
```

### 4. Jenkins 초기 설정

1. http://localhost:9090 접속
2. **자격증명 등록**: Dashboard → Manage Jenkins → Credentials
   - Kind: `Username with password`
   - Username: `jenkins`
   - Password: `jenkins123`
   - ID: `svn-credentials`

3. **파이프라인 Job 생성**:
   - New Item → `commerce-build` → Pipeline 선택
   - Pipeline 설정:
     - Definition: `Pipeline script from SCM`
     - SCM: `Subversion`
     - Repository URL: `svn://svn/commerce/trunk`
     - Credentials: `svn-credentials`
     - Script Path: `Jenkinsfile`

4. **첫 빌드 실행**: Build Now 클릭

---

## API 엔드포인트

### 상품 API

| Method | URL | 설명 |
|--------|-----|------|
| GET | `/api/products` | 전체 상품 목록 |
| GET | `/api/products/{id}` | 상품 상세 |
| GET | `/api/products/category/{category}` | 카테고리별 조회 |
| GET | `/api/products/search?keyword=노트북` | 상품 검색 |

### 장바구니 API

| Method | URL | 설명 |
|--------|-----|------|
| GET | `/api/cart/{sessionId}` | 장바구니 조회 |
| POST | `/api/cart/add` | 상품 추가 |
| PUT | `/api/cart/{cartItemId}` | 수량 변경 |
| DELETE | `/api/cart/{cartItemId}` | 항목 삭제 |
| DELETE | `/api/cart/clear/{sessionId}` | 전체 비우기 |
| POST | `/api/cart/order/{sessionId}` | 주문 (장바구니 초기화) |

---

## 개발 도구

- **H2 콘솔** (DB 확인): http://localhost:8888/commerce/h2-console
  - JDBC URL: `jdbc:h2:mem:commercedb`
  - User: `sa` / Password: 없음

- **Tomcat 직접 접속**: http://localhost:8888/commerce/api/products

---

## SVN 계정

| 계정 | 비밀번호 | 권한 |
|------|---------|------|
| jenkins | jenkins123 | read/write |
| admin | admin123 | read/write |

---

## 서비스 중지

```bash
docker-compose down          # 컨테이너만 중지 (볼륨 유지)
docker-compose down -v       # 컨테이너 + 볼륨 전체 삭제
```
# royproject
