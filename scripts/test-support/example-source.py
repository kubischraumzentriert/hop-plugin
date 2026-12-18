"""Loopback-only source for the multi-source example. Requires asyncua."""
import asyncio
import sys
from asyncua import Server, ua

async def main():
    port, offset = map(int, sys.argv[1:])
    server = Server()
    await server.init()
    server.set_endpoint(f"opc.tcp://127.0.0.1:{port}/source/")
    server.set_security_policy([ua.SecurityPolicyType.NoSecurity])
    ns = await server.register_namespace("urn:hop:example:source")
    folder = await server.nodes.objects.add_object(ua.NodeId("Source", ns), "Source")
    counter = await folder.add_variable(ua.NodeId("Sequence", ns), "Sequence", ua.Variant(offset, ua.VariantType.Int64))
    async with server:
        print("READY", flush=True)
        while True:
            offset += 1
            await counter.write_value(ua.Variant(offset, ua.VariantType.Int64))
            await asyncio.sleep(0.2)

asyncio.run(main())
