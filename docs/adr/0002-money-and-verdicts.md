# 2. Integers for money and a breakdown that adds up

Status: accepted, January 2027

## Context

Official prices have three decimals and arrive as text ("1,329"). The app shows a saving together
with its parts, and a cent that does not add up makes the whole figure look wrong.

## Decision

- A price is an integer number of thousandths of a euro, parsed digit by digit. Amounts are integer cents.
- Saving and detour are each rounded to cents, and the net is the difference of the rounded parts.
- Distances are straight lines multiplied by 1.3 to approximate roads, both ways.
- Less than 0.50 € either way means "the same". The driver can ask for a higher minimum saving.

## Consequences

- The net can differ by one cent from a calculation that only rounds at the end. What is shown adds up.
- The 1.3 factor is an average and will be wrong next to a river or a motorway. Real routes replace it later.
