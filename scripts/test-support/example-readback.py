import asyncio
from asyncua import Client

async def main():
    for _ in range(120):
        try:
            async with Client("opc.tcp://127.0.0.1:4861/multi-source/", timeout=2) as client:
                ns = await client.get_namespace_index("urn:hop:example:multi-source")
                async def read(name):
                    return await client.get_node(f"ns={ns};s={name}").read_value()
                a, b = await read("SequenceA"), await read("SequenceB")
                fresh_a = await read("Diagnose/SourceA/Freshness")
                fresh_b = await read("Diagnose/SourceB/Freshness")
                if 1000 < a < 100000 and b >= 100000 and fresh_a == fresh_b == "FRESH":
                    print("multi-source readback: PASS")
                    return
        except Exception:
            pass
        await asyncio.sleep(1)
    raise RuntimeError("Multi-source values or freshness did not arrive")

asyncio.run(main())
