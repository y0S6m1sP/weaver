/**
 * @name Extract Call Graph
 * @kind problem
 * @id java/custom/call-graph
 */

import java

from Callable caller, Callable callee, string relation
where
  caller.fromSource() and
  (
    exists(Call call |
      call.getEnclosingCallable() = caller and
      call.getCallee() = callee and
      relation = "direct"
    )
    or
    callee.fromSource() and
    caller.callsImpl(callee) and
    not caller.calls(callee) and
    relation = "poly"
  )
select caller.getQualifiedName(), relation, callee.getQualifiedName()
