/*
 * My Project
 */

package lexer;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import token.Token;
import token.TokenType;

public final class TokenStatistics {
    private final Map<TokenType, Integer> countsByType;

    private TokenStatistics(Map<TokenType, Integer> countsByType) {
        this.countsByType = countsByType;
    }

    public static TokenStatistics of(List<Token> tokens) {
        Map<TokenType, Integer> counts = new EnumMap<>(TokenType.class);
        for (Token token : tokens) {
            counts.merge(token.type(), 1, Integer::sum);
        }
        return new TokenStatistics(counts);
    }

    public int count(TokenType type) {
        return countsByType.getOrDefault(type, 0);
    }

    public int total() {
        int total = 0;
        for (int count : countsByType.values()) {
            total += count;
        }
        return total;
    }

    public TokenType mostFrequent() {
        TokenType best = null;
        int bestCount = 0;
        for (Map.Entry<TokenType, Integer> entry : countsByType.entrySet()) {
            if (entry.getValue() > bestCount) {
                best = entry.getKey();
                bestCount = entry.getValue();
            }
        }
        return best;
    }
}
