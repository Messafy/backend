Messafy Backend Diagrams

PlantUML sources for the backend architecture, following the C4 model from the outside in. Render them with any PlantUML 1.2023+ build (the C4 macros come from the bundled standard library) or the PlantUML plugin of your IDE.

c4/1-system-context.puml shows Messafy, its users and the external systems it relies on. c4/2-containers.puml opens the system into the web app, the landing page and what runs on the VPS: cloudflared, kamal-proxy, the backend API and MongoDB. The level 3 files open the backend API: c4/3-components-modules.puml shows the Spring Modulith modules and how they depend on each other, and one file per module (account, notes, notify, share) shows its components by layer. The level 4 files show the code that matters most: the Account and Note aggregates and the note status lifecycle.

ddd/messafy.cml is the context map in Context Mapper Language and the source of truth for the DDD view: open it with the Context Mapper plugin for VS Code, IntelliJ or Eclipse to validate it and generate the graphical map. It shows account as the upstream context that publishes account :: api, notes and notify as downstream contexts that conform to it, share as the shared kernel and the anticorruption layer that keeps Resend out of notify.

The sequence folder covers the main flows end to end: registration with email verification, login, sending a shared note with realtime delivery, the path a request follows through Cloudflare, rate limiting and security, and a deploy with Kamal.
