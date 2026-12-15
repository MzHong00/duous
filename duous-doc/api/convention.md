# api 컨벤션 (Spring Boot)

duous-api 코드를 작성할 때 항상 따르는 규칙이다.

## 작업 흐름

1. 관련된 기존 코드와 이 문서를 먼저 확인하고, 재사용할 코드를 찾는다.
2. 이 문서의 규칙대로 구현한다.
3. 변경한 코드를 이 문서의 규칙 항목별로 하나씩 대조해 검토한다.
4. 어긋난 곳을 고치고 3단계로 돌아간다. 검토 사항이 더 나오지 않을 때까지 반복한다.
5. 변경한 동작을 테스트나 실행으로 확인한다.
6. 새로 정한 규칙이나 문서에 반영할 변경이 있으면 "마크다운에 반영할까요?"라고 묻고, 승인받은 뒤 반영한다. 대상 문서는 `duous-doc/README.md`의 문서 목록을 따른다.
7. 변경 내용, 검증 결과, 검토에서 고친 점을 짧게 알린다.

## 공통 규칙

### 원칙

- 기존 코드의 이름과 패턴을 따르고, 참고할 코드가 없으면 Spring 공식 문서와 일반적인 관례를 따른다.
- 기존 패턴이 관례에 어긋나 문제가 있으면 관례로 바꾸자고 제안한다.
- 보안·성능·데이터 정합성·유지보수성을 고려한다.

### 구조

- 최대한 짧고 단순하게, 기존 코드를 재사용한다. 같은 로직을 중복해서 만들지 않는다.
- 새 클래스·래핑은 반드시 필요할 때만 만든다. 구현체가 하나뿐인 인터페이스는 만들지 않는다(Repository 예외).
- 메서드는 한 가지 일만 하고, 인자는 적게 둔다.
- 접근 범위는 가장 좁게 둔다(다른 패키지에서 안 쓰면 package-private).

### 네이밍

- 이름만으로 의도가 드러나게 짓는다.
- boolean 변수·메서드는 is/has/can/should를 붙인다. Entity·DTO 필드는 접두어 없이 쓴다(`done`, JSON 이름 어긋남 방지).
- 클래스는 역할 접미어를 붙인다(`Controller`, `Service`, `Repository`, `Request`, `Response`).
- `Optional` 반환은 `findXxx`, 없으면 예외를 던지는 조회는 `getXxx`.

### 작성 규칙

- 조건은 단순하게: 삼항은 1단계까지, 예외 조건은 앞에서 먼저 반환한다.
- 최신 표준 문법을 쓴다(`record`, switch 식, 패턴 매칭, `Stream.toList()`).
- 문자열·매직 넘버는 상수로 분리한다.
- null 대신 `Optional`(반환값만)이나 빈 컬렉션을 반환한다. `Object`·raw 타입은 쓰지 않는다.
- 필드는 가능하면 `final`로 둔다.

### 주석

- 코드로 드러나지 않는 이유만 짧게 쓴다.

### 오류 처리

- 오류를 숨기지 않는다. 빈 `catch` 금지, 감쌀 때는 원인(cause)을 넘긴다.
- try-catch로 오류 응답을 만들지 않는다. 응답 변환은 `GlobalExceptionHandler`가 한다.
- 오류 응답에 스택 트레이스·내부 메시지를 담지 않는다.

### 로깅

- `@Slf4j` + `{}` 자리표시자를 쓴다(문자열 결합 금지).
- `error` 예상 못 한 오류, `warn` 복구 가능한 이상, `info` 주요 상태 변화, `debug` 개발용.
- 같은 예외는 한 곳에서만 로그를 남긴다(남기고 다시 던지지 않는다).
- 토큰·비밀값·개인정보는 남기지 않는다.

### 레이어

- Controller: 요청 검증·응답 변환만. Service: 비즈니스 로직·권한 체크·트랜잭션. Repository: 데이터 접근만.
- Entity는 응답으로 내보내지 않고 DTO로 변환한다.
- 의존성은 생성자 주입만 쓴다(`private final` + `@RequiredArgsConstructor`).

### 트랜잭션

- `@Transactional`은 Service public 메서드에, 조회는 `readOnly = true`.
- 같은 클래스 안의 호출에는 적용되지 않는다(프록시 미경유).
- 트랜잭션 안에서 외부 API 호출·파일 업로드 등 오래 걸리는 작업을 하지 않는다.

### DTO·검증

- DTO는 `record`, 이름은 `XxxRequest`·`XxxResponse`.
- 형식 검증은 `@Valid` + Bean Validation, 비즈니스 검증은 Service에서 한다.
- 요청 DTO로 서버가 정하는 값(id, 작성자, 생성 시각)을 받지 않는다.
- Entity → DTO 변환은 응답 DTO의 `from(entity)`로 한다.

### Entity·JPA

- `@Data`·`@Setter`·`@EqualsAndHashCode` 금지. 값 변경은 의도가 드러나는 메서드로 한다.
- 기본 생성자는 `@NoArgsConstructor(access = PROTECTED)`.
- 연관은 LAZY로 두고(`@ManyToOne`은 명시), N+1은 fetch join·`@EntityGraph`로 막는다. 컬렉션 fetch join과 페이징은 같이 쓰지 않는다.
- enum은 `@Enumerated(STRING)`.
- 수정은 변경 감지로 반영한다(`save()` 재호출 금지).
- 쿼리는 파라미터 바인딩만 쓴다(문자열 결합 금지).

### API 설계

- 경로: 소문자 복수 명사, 여러 단어는 kebab-case. 동사는 HTTP 메서드로 표현한다.
- 메서드: 조회 `GET`, 생성 `POST`, 부분 수정 `PATCH`, 삭제 `DELETE`.
- 상태 코드
  - 성공: 조회·수정 `200`, 생성 `201`(+ `Location` 헤더), 삭제 등 본문 없음 `204`
  - 실패: 검증 `400`, 미인증 `401`, 권한 없음 `403`, 없음 `404`, 상태 충돌 `409`
- JSON 필드는 camelCase, 시점은 ISO-8601(UTC).
- 계속 늘어나는 목록은 페이징한다.

### 보안

- 비밀값은 환경 변수로 주입한다(코드·`application.yaml` 금지).
- 클라이언트 값은 신뢰하지 않는다. 권한 판단 값은 인증 정보와 DB에서 가져온다.

### 테스트

- 이름은 조건과 결과가 드러나게, given-when-then 순서로, 검증은 AssertJ로 한다.
- Controller `@WebMvcTest`, Repository `@DataJpaTest`, Service 단위 테스트.
- Repository 테스트는 실제 PostgreSQL(Testcontainers)로 한다.
- Mock 빈은 `@MockitoBean`(`@MockBean`은 제거됨).

## 프로젝트 규칙

- 패키지 구조: `duous-doc/api/structure.md`.
- 인증: Spring Security. 사용자 ID는 인증 정보에서만 가져온다.
- 인가: 워크스페이스 데이터는 Service에서 `WorkspaceAccessChecker`로 멤버십을 확인한다(단건은 그 데이터의 workspaceId로). DB에 RLS가 없어 서버가 유일한 방어선이다.
  - 비멤버 `404`, 멤버지만 권한 부족 `403`.
- 예외: `BusinessException(ErrorCode)`로 던진다. 오류 응답은 모두 `ProblemDetail`(RFC 9457)로 통일하고, `ErrorCode` 응답은 `code` 속성을 담는다. Security 401·403은 `AuthenticationEntryPoint`·`AccessDeniedHandler`에서 같은 형식으로 응답한다.
- 경로: `/api` 시작. 목록·생성 `/api/workspaces/{id}/todos`, 단건 `/api/todos/{id}`.
- 시간 타입: 시점 `Instant`, 날짜 `LocalDate`, 시각 `LocalTime`.
- JPA 설정: `open-in-view: false`, `ddl-auto: validate`.
- 테스트: 기능마다 "다른 워크스페이스 사용자는 접근할 수 없다"를 검증한다.
