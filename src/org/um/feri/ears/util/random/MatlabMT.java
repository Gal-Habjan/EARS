package org.um.feri.ears.util.random;

/**
 * Mersenne Twister MT19937 seeded and converted to double as in MATLAB:
 * with the same seed, nextDouble() returns the same numbers as rand after rng(seed, 'twister').
 */
public class MatlabMT extends RandomGenerator {

	private final int[] mt = new int[624];
	private int idx;

	public MatlabMT(long seed) {
		mt[0] = (int) seed == 0 ? 5489 : (int) seed;
		for (int i = 1; i < 624; i++) {
			mt[i] = 1812433253 * (mt[i - 1] ^ (mt[i - 1] >>> 30)) + i;
		}
		idx = 624;
	}

	private int next32() {
		if (idx == 624) {
			for (int i = 0; i < 624; i++) {
				int y = (mt[i] & 0x80000000) | (mt[(i + 1) % 624] & 0x7fffffff);
				mt[i] = mt[(i + 397) % 624] ^ (y >>> 1) ^ ((y & 1) * 0x9908b0df);
			}
			idx = 0;
		}
		int y = mt[idx++];
		y ^= y >>> 11;
		y ^= (y << 7) & 0x9d2c5680;
		y ^= (y << 15) & 0xefc60000;
		return y ^ (y >>> 18);
	}

	@Override
	protected int next(int bits) {
		return next32() >>> (32 - bits);
	}

	@Override
	public double nextDouble() {
		int a = next32() >>> 5, b = next32() >>> 6;
		return (a * 67108864.0 + b) / 9007199254740992.0;
	}

	@Override
	void nextBytes(byte[] bytes, int start, int len) {
		for (int i = start; i < start + len; i++) {
			bytes[i] = (byte) next(8);
		}
	}

	/** Box-Muller with own log and cos, identical to randn.m. */
	static double toNormal(double u1, double u2) {
		return Math.sqrt(-2 * myLog(1 - u1)) * myCos2Pi(u2);
	}

	private static double myLog(double x) {
		int e = 0;
		while (x < 0.7071067811865476) { x *= 2; e--; }
		while (x >= 1.4142135623730951) { x /= 2; e++; }
		double s = (x - 1) / (x + 1), z = s * s, p = 0;
		for (int k = 23; k >= 1; k -= 2) p = p * z + 1.0 / k;
		return e * 0.6931471805599453 + 2 * s * p;
	}
	private static double myCos2Pi(double u) {
		double t = u * 4;
		int q = (int) Math.floor(t + 0.5);
		double r = (t - q) * 1.5707963267948966, z = r * r, c = 1, s = 1;
		for (int k = 18; k >= 2; k -= 2) c = 1 - z / (k * (k - 1)) * c;
		for (int k = 19; k >= 3; k -= 2) s = 1 - z / (k * (k - 1)) * s;
		s = r * s;
		switch (q % 4) {
			case 0: return c;
			case 1: return -s;
			case 2: return -c;
			default: return s;
		}
	}
}
