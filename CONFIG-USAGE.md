# 통합 설정 파일 사용법

## 개요
기존의 여러 YAML 파일과 properties 파일들을 통합하여 관리하기 쉽게 정리했습니다.

## 파일 구조

### 통합된 파일들
- `k8s/all-in-one.yaml` - 모든 Kubernetes 리소스 통합
- `src/main/resources/application-unified.properties` - 모든 환경 설정 통합
- `.env.local` - 로컬 개발 환경변수
- `.env.docker` - Docker 환경변수

### 기존 파일들 (백업 권장)
- `k8s/` 폴더의 개별 YAML 파일들
- `application-*.properties` 파일들

## 사용 방법

### 1. 로컬 개발
```bash
# .env.local 파일의 값들을 환경변수로 설정하거나
# IDE에서 application-unified.properties 사용
spring.profiles.active=local
```

### 2. Docker 환경
```bash
# docker-compose.yml에서 .env.docker 파일 사용
docker-compose --env-file .env.docker up
```

### 3. Kubernetes 환경
```bash
# 통합 YAML 파일로 배포
kubectl apply -f k8s/all-in-one.yaml
```

## 주요 변경사항

### YAML 파일 통합
- 중복된 리소스 제거 (Namespace, Secrets 등)
- 최신 설정 기준으로 통합
- 의존성 순서 정리

### Properties 파일 통합
- 환경변수 기반으로 모든 설정 통합
- 기본값 설정으로 유연성 확보
- 환경별 오버라이드 가능

## 환경변수 우선순위
1. 시스템 환경변수
2. .env 파일
3. application-unified.properties의 기본값

## 마이그레이션 가이드

### 기존 설정에서 통합 설정으로
1. `application-unified.properties`를 메인 설정 파일로 사용
2. 환경별 차이점은 환경변수로 오버라이드
3. K8s 배포시 `all-in-one.yaml` 사용

### 주의사항
- 기존 파일들은 백업 후 제거 권장
- 환경변수 값들을 실제 환경에 맞게 수정 필요
- Google OAuth, JWT Secret 등 보안 정보 업데이트 필요