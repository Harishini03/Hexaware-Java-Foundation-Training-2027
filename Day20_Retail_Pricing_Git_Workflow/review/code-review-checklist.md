# Pull Request Review – Festive Discount

## Checklist
- [ ] Correctness: discount boundaries, rounding and zero-price behavior.
- [ ] Tests: normal, 0%, 100%, invalid and boundary values.
- [ ] Security: no user-controlled SQL/string execution; no secrets committed.
- [ ] Readability: meaningful names, small methods and clear validation.
- [ ] Compatibility: no breaking API change without migration notes.

## Sample written review comments
1. **Naming:** Rename `x` to `discountPercent` so the unit is clear.
2. **Logic:** Validate the discount range before calculating the final price.
3. **Error handling:** Reject NaN and infinity as well as negative prices.
4. **Tests:** Add tests for 0%, 100%, values just outside the accepted range and rounding.
5. **Readability:** Extract the rounding rule into a named helper if multiple pricing paths use it.

These are example review comments for the exercise, not comments posted by an external reviewer.
