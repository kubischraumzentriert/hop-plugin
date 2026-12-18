import asyncio
from asyncua import Client

async def main():
    for _ in range(90):
        try:
            async with Client("opc.tcp://127.0.0.1:4858/hop-test/", timeout=2) as client:
                ns = await client.get_namespace_index("urn:hop:opcua:server:test")
                temperature = await client.get_node(f"ns={ns};s=Temperature").read_value()
                pressure = await client.get_node(f"ns={ns};s=Pressure").read_value()
                if temperature == 42 and pressure == 105:
                    print("OPC UA readback: PASS")
                    return
        except Exception:
            pass
        await asyncio.sleep(1)
    raise RuntimeError("Server did not publish expected values")

asyncio.run(main())
