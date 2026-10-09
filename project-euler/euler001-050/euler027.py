from math import sqrt

# We precompute some primes
limit = 100000
sieve = list(range(limit))

for n in sieve[2:]:
    if n:
        for j in range(2, -(-limit//n)):
            sieve[n*j] = 0

# b must be positive and a prime otherwise for n=0 we would already
# get a non prime

# a must be even oftherwise for odd ns we would get even numbers

# We can also use some analysis to know when the polynomial is
# negative. The polynomial will be negative at some point iff it has
# real roofs iff a^2 - 4b > 0 (from the classic roots formula). If a >
# 0, we don't really care about it because it will always be positive
# for n>0. If a < 0 and there are roots, they will necessarily be
# positive, and we need to ensure they are large enough for the first
# max values of the sequence to be positive, if we want to improve the
# longest sequence already found. But applying again the classic roots
# formula that implies that -a > 2*max and -a < max + b/max, which
# with b < 1000 and an already lower bound of max=40 will always be
# impossible. Thus, we can ignore polynomials with a<0 which are not
# always positive

longest_sequence = 40
product = 41

for b in filter(bool, sieve[:1000]):

    min_a = -int(sqrt(4*b))
    if min_a % 2 == 0:
        min_a += 1
    for a in range(min_a, 1000, 2):
        n = 0
        while (p := n**2 + a*n + b) > 0 and sieve[p]:
            n += 1
        if n > longest_sequence:
            longest_sequence = n
            product = a*b


print(product)
