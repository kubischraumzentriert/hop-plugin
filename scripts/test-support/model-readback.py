"""Read the example model independently of the Hop process."""
import asyncio
from asyncua import Client, ua

URI = "urn:kubischraumzentriert:pdi:model-server:synthetic-v1"
TARGETS = {
    "Workplace.1.035/BucketTransport/bucket_transport_id": "SYNTH-BUCKET-0007",
    "Workplace.1.040/CastingVessel/process_snapshot/amount_of_material/value": 42.5,
    "Workplace.1.040/CastingVessel/CurrentShot/MeasurementPosition1/fill_level": 8.25,
}

async def main():
    last = None
    for _ in range(90):
        try:
            async with Client("opc.tcp://127.0.0.1:4861/model/", timeout=3) as client:
                ns = await client.get_namespace_index(URI)
                for target, expected in TARGETS.items():
                    value = await client.get_node(ua.NodeId(target, ns)).read_data_value()
                    if not value.StatusCode.is_good() or value.Value.Value != expected:
                        raise ValueError(f"{target}: {value}")
                print("Model Server multi-source readback: PASS")
                return
        except Exception as error:
            last = error
        await asyncio.sleep(1)
    raise RuntimeError(f"Model readback failed: {last}")

asyncio.run(main())
