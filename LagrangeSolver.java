import java.io.FileReader;
import java.math.BigInteger;
import java.util.*;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class LagrangeSolver {

    public static void main(String[] args) throws Exception {
        BigInteger c1 = solvePolynomial("testcase1.json");
        System.out.println("Testcase1 c = " + c1.toString());

        BigInteger c2 = solvePolynomial("testcase2.json");
        System.out.println("Testcase2 c = " + c2.toString());
    }

    private static BigInteger decodeValue(String valueStr, int base) {
        return new BigInteger(valueStr, base);
    }

    private static BigInteger lagrangeInterpolation(List<BigInteger[]> points, BigInteger x) {
        BigInteger result = BigInteger.ZERO;

        for (int i = 0; i < points.size(); i++) {
            BigInteger xi = points.get(i)[0];
            BigInteger yi = points.get(i)[1];
            BigInteger term = yi;

            for (int j = 0; j < points.size(); j++) {
                if (i != j) {
                    BigInteger xj = points.get(j)[0];
                    term = term.multiply(x.subtract(xj)).divide(xi.subtract(xj));
                }
            }

            result = result.add(term);
        }

        return result;
    }

    private static BigInteger solvePolynomial(String filePath) throws Exception {
        JSONObject data = (JSONObject) new JSONParser().parse(new FileReader(filePath));
        JSONObject keysObj = (JSONObject) data.get("keys");
        int k = ((Number) keysObj.get("k")).intValue();

        List<BigInteger[]> points = new ArrayList<>();

        for (Object keyObj : data.keySet()) {
            String key = keyObj.toString();
            if (!key.equals("keys")) {
                int x = Integer.parseInt(key);
                JSONObject pointObj = (JSONObject) data.get(key);
                BigInteger y = decodeValue(pointObj.get("value").toString(), Integer.parseInt(pointObj.get("base").toString()));
                points.add(new BigInteger[] { BigInteger.valueOf(x), y });
            }
        }

        // Sort points by x-coordinate
        points.sort(Comparator.comparing(p -> p[0]));

        // Use first k points for interpolation
        if (points.size() < k) {
            throw new Exception("Not enough points for interpolation: found " + points.size() + ", required " + k);
        }

        List<BigInteger[]> selectedPoints = points.subList(0, k);

        // Evaluate polynomial at x = 0 to get constant term
        return lagrangeInterpolation(selectedPoints, BigInteger.ZERO);
    }
}