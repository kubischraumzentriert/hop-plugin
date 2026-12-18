"""Synthetic loopback sources for the Model Server example. Requires asyncua."""
import asyncio
import sys
from asyncua import Server, ua

async def main():
    kind = sys.argv[1]
    port = {"casting": 4859, "filling": 4860}[kind]
    tags = ({"C1040_K01_MAT_KG": 42.5, "C1040_SHOT_P1_FILL_MM": 8.25}
            if kind == "casting" else {"F1035_BKT_TRSP_NR": "SYNTH-BUCKET-0007"})
    server = Server()
    await server.init()
    server.set_endpoint(f"opc.tcp://127.0.0.1:{port}/source/")
    server.set_security_policy([ua.SecurityPolicyType.NoSecurity])
    ns = await server.register_namespace("urn:hop:example:model-source")
    folder = await server.nodes.objects.add_object(ua.NodeId("Source", ns), "Source")
    nodes = {}
    for tag, value in tags.items():
        nodes[tag] = await folder.add_variable(ua.NodeId(tag, ns), tag, value)
        await nodes[tag].set_writable()
    async with server:
        print("READY", flush=True)
        while True:
            await asyncio.sleep(3600)

asyncio.run(main())
