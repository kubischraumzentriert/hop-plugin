"""Isolated OPC UA server for local write tests. Requires asyncua."""
import asyncio
import sys
from asyncua import Client, Server, ua

ENDPOINT = "opc.tcp://127.0.0.1:4857/write-test/"
NAMESPACE = "urn:hop:opcua:write-test"

async def check(expected):
    async with Client(ENDPOINT) as client:
        ns = await client.get_namespace_index(NAMESPACE)
        value = await client.get_node(ua.NodeId("Target", ns)).read_value()
        if value != expected:
            raise RuntimeError(f"Expected {expected}, got {value}")

async def serve():
    server = Server()
    await server.init()
    server.set_endpoint(ENDPOINT)
    ns = await server.register_namespace(NAMESPACE)
    target = await server.nodes.objects.add_variable(ua.NodeId("Target", ns), "Target",
                                                    ua.Variant(0, ua.VariantType.Int32))
    await target.set_writable()
    await server.nodes.objects.add_variable(ua.NodeId("ReadOnly", ns), "ReadOnly",
                                           ua.Variant(0, ua.VariantType.Int32))
    async with server:
        print("READY", flush=True)
        await asyncio.Event().wait()

if __name__ == "__main__":
    asyncio.run(check(int(sys.argv[1])) if len(sys.argv) > 1 else serve())
