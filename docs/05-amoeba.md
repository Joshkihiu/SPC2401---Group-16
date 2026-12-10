# Section 5 – Amoeba Case Study
## 5.1 Map KYUCampusGrade onto Amoeba
| KYUCampusGrade element | Amoeba equivalent and role |
|---|---|
| Lecturer's office PC | Amoeba workstation running the client process |
| Server host running GradeService | Amoeba processor-pool server / object server |
| Registry lookup of "GradeService" | Amoeba name service / directory service |
| Pool of spare server CPUs | Amoeba processor pool |
## 5.2 Capabilities
Amoeba capability fields: port, object, rights, check.
A lecturer holds a capability with all rights: {port=P, object=O, rights=ALL, check=C}. To create a read-only capability for students, the server copies the capability, sets rights=READ, and issues a new check value tied to those reduced rights. The student cannot turn it back into a write capability because the check field is validated by the server against its stored value; changing rights without the server recomputing check makes the capability invalid.
## 5.3 Amoeba communication pseudocode
Server with 4 workers:
```
port = create_port()
listeners = empty map
marks = empty map
for i = 1 to 4 spawn worker:
    loop:
        req = getreq(port)
        case req.op of
            SUBMIT: marks[req.sid + req.unit] = req.mark; putrep(port, req, OK)
            GET: putrep(port, req, marks[req.sid + req.unit] or -1)
            SUBSCRIBE: listeners[req.sid] = req.listener_cap; putrep(port, req, OK)
            PUBLISH: copy = snapshot(listeners); for each listener in copy: send listener.markPublished(req.unit); putrep(port, req, OK)
        end case
    end loop
end for
```
Client:
```
req.op = GET
req.sid = "KYU001"
req.unit = "SPC2401"
reply = trans(server_cap, req)
print reply.mark
```
Amoeba's group communication / multicast feature would deliver "marks published" to many students efficiently.
## 5.4 Evaluate Amoeba
| Type | Point |
|---|---|
| Strength | Processor pool gives dynamic load balancing across CPUs. |
| Strength | Capability-based security gives fine-grained read/write rights. |
| Weakness | Old ecosystem and limited modern tooling. |
| Weakness | Requires a homogeneous Amoeba-style environment. |
| Lesson | Modern middleware/cloud uses capability-like tokens and pooled workers for scalable remote services. |