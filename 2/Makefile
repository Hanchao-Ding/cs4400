JAVAC = javac
JAVA  = java
OUT   = out
# Exclude any HW3 files if they live beside HW5
SRC   = $(shell find src -name "*.java" ! -name "Xcsk.java" ! -name "CSK.java")

.PHONY: all compile clean run test

all: compile

$(OUT):
	mkdir -p $(OUT)

compile: $(OUT)
	@echo "== Compiling =="
	$(JAVAC) -d $(OUT) $(SRC)

# Discover the main class name by locating Xcesk.class anywhere under OUT
define RUN_XCESK
MAIN=$$( if [ -f "$(OUT)/Xcesk.class" ]; then \
            echo Xcesk; \
         else \
            find "$(OUT)" -name Xcesk.class | head -n1 | \
              sed 's#^$(OUT)/##; s#/Xcesk.class$$##; s#/#.#g'; \
         fi ); \
if [ -z "$$MAIN" ]; then \
  echo "Could not find Xcesk.class under $(OUT)/"; exit 1; \
fi; \
$(JAVA) -cp "$(OUT)" "$$MAIN"
endef

run: compile
	@$(RUN_XCESK)

test: compile
	@set -e; tfail=0; \
	for f in Tests/*-in.ss; do \
	  base=$${f%-in.ss}; name=$${base##Tests/}; expect="$${base}-out.ss"; \
	  echo "== Running $$name"; \
	  MAIN=$$( if [ -f "$(OUT)/Xcesk.class" ]; then \
                echo Xcesk; \
              else \
                find "$(OUT)" -name Xcesk.class | head -n1 | \
                  sed 's#^$(OUT)/##; s#/Xcesk.class$$##; s#/#.#g'; \
              fi ); \
	  if [ -z "$$MAIN" ]; then echo "Could not find Xcesk.class under $(OUT)/"; exit 1; fi; \
	  $(JAVA) -cp "$(OUT)" "$$MAIN" < "$$f" > .test_out; \
	  if diff -u .test_out "$$expect"; then echo "✓ $$name PASS"; \
	  else echo "✗ $$name FAIL"; tfail=1; fi; \
	done; rm -f .test_out; \
	if [ $$tfail -eq 0 ]; then echo "All tests passed."; else echo "Some tests failed."; exit 1; fi

clean:
	rm -rf $(OUT) .test_out
