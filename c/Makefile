CC = cc
CFLAGS = -O3 -std=c11 -Wall -Wextra -Wpedantic
typo: typo.c
	$(CC) $(CFLAGS) -o typo typo.c
test: typo
	sh test.sh
clean:
	rm -f typo
.PHONY: test clean
