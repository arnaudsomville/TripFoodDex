.PHONY: build clean validate
build:
	./scripts/build-apk.sh
clean:
	gradle --no-daemon clean

validate:
	python3 scripts/validate_catalog.py
