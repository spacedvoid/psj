(Due to the assignment's requirements, the initial CFG has ambiguities that needs to be resolved.
The final CFG and the SLR parsing table are described at the last section.)

The initial CFG is as below(expanded all `|` into separate productions, `''` is the epsilon):

```text
CODE'    -> CODE
CODE     -> VDECL CODE
CODE     -> FDECL CODE
CODE     -> CDECL CODE
CODE     -> ''
VDECL    -> vtype id semi
VDECL    -> vtype ASSIGN semi
ASSIGN   -> id assign RHS
RHS      -> EXPR
RHS      -> literal
RHS      -> character
RHS      -> boolstr
EXPR     -> EXPR addsub EXPR
EXPR     -> EXPR multdiv EXPR
EXPR     -> lparen EXPR rparen
EXPR     -> id
EXPR     -> num
FDECL    -> vtype id lparen ARG rparen lbrace BLOCK RETURN rbrace
ARG      -> vtype id MOREARGS
ARG      -> ''
MOREARGS -> comma vtype id MOREARGS
MOREARGS -> ''
BLOCK    -> STMT BLOCK
BLOCK    -> ''
STMT     -> VDECL
STMT     -> ASSIGN semi
STMT     -> if lparen COND rparen lbrace BLOCK rbrace ELSE
STMT     -> while lparen COND rparen lbrace BLOCK rbrace
COND     -> COND comp COND
COND     -> boolstr
ELSE     -> else lbrace BLOCK rbrace
ELSE     -> ''
RETURN   -> return RHS semi
CDECL    -> class id lbrace ODECL rbrace
ODECL    -> VDECL ODECL
ODECL    -> FDECL ODECL
ODECL    -> ''
```

The non-terminal `EXPR` has an ambiguity:
addition/subtraction has the same priority with multiplications/divisions,
so a token list can be parsed into two trees based on the priority.

So we change the productions to prioritize parenthesis first,
then multiplications and divisions, and lastly additions and subtractions.

```diff
- EXPR     -> EXPR addsub EXPR
- EXPR     -> EXPR multdiv EXPR
- EXPR     -> lparen EXPR rparen
- EXPR     -> id
- EXPR     -> num
+ EXPR     -> MDEXPR addsub EXPR
+ EXPR     -> MDEXPR
+ MDEXPR   -> BEXPR multdiv MDEXPR
+ MDEXPR   -> BEXPR
+ BEXPR    -> lparen EXPR rparen
+ BEXPR    -> id
+ BEXPR    -> num
```

Then, `COND` also has an ambiguity:
repeated tokens of pattern `boolstr comp boolstr comp boolstr comp ...` can be made into a tree in any shape.
Because SLR parsers does not need the grammar to be left-factored,
we randomly set to evaluate comparisons from left to right:

```diff
- COND     -> COND comp COND
+ COND     -> boolstr comp COND
```

The final CFG is as below:

```text
CODE'    -> CODE
CODE     -> VDECL CODE
CODE     -> FDECL CODE
CODE     -> CDECL CODE
CODE     -> ''
VDECL    -> vtype id semi
VDECL    -> vtype ASSIGN semi
ASSIGN   -> id assign RHS
RHS      -> EXPR
RHS      -> literal
RHS      -> character
RHS      -> boolstr
EXPR     -> MDEXPR addsub EXPR
EXPR     -> MDEXPR
MDEXPR   -> BEXPR multdiv MDEXPR
MDEXPR   -> BEXPR
BEXPR    -> lparen EXPR rparen
BEXPR    -> id
BEXPR    -> num
FDECL    -> vtype id lparen ARG rparen lbrace BLOCK RETURN rbrace
ARG      -> vtype id MOREARGS
ARG      -> ''
MOREARGS -> comma vtype id MOREARGS
MOREARGS -> ''
BLOCK    -> STMT BLOCK
BLOCK    -> ''
STMT     -> VDECL
STMT     -> ASSIGN semi
STMT     -> if lparen COND rparen lbrace BLOCK rbrace ELSE
STMT     -> while lparen COND rparen lbrace BLOCK rbrace
COND     -> boolstr
COND     -> boolstr comp COND
ELSE     -> else lbrace BLOCK rbrace
ELSE     -> ''
RETURN   -> return RHS semi
CDECL    -> class id lbrace ODECL rbrace
ODECL    -> VDECL ODECL
ODECL    -> FDECL ODECL
ODECL    -> ''
```

So the resulting SLR table is:
![](slr-table.png)

(Source: http://jsmachines.sourceforge.net/machines/slr.html)
