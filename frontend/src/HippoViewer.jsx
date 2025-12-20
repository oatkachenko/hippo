import {useEffect, useRef, useState} from "react";

export default function HippoViewer() {
    const [blocks, setBlocks] = useState(() => []);
    const wsRef = useRef(null);

    useEffect(() => {
        const ws = new WebSocket("ws://localhost:8080/stat");
        ws.binaryType = "arraybuffer";
        wsRef.current = ws;

        ws.onmessage = (ev) => {
            const dv = new DataView(ev.data);

            let offset = 0;
            const total = dv.getInt32(offset, true);
            offset += 4;
            const added = dv.getInt32(offset, true);
            offset += 4;
            const removed = dv.getInt32(offset, true);
            offset += 4;
            const modified = dv.getInt32(offset, true);
            offset += 4;
            console.log(`total: ${total}, added: ${added}, removed: ${removed}, modified: ${modified}`);
            setBlocks((prev) => {
                const next = Array.from(prev).fill(0, 0, total);
                for (let i = 0; i < modified; i++) {
                    next[dv.getInt32(offset, true)] = 1;
                    offset += 4;
                }
                return next;
            });
        };

        return () => ws.close();
    }, []);

    return (
        <div>
            <h2>Hippo Heap View</h2>
            <div style={{
                display: "grid",
                gridTemplateColumns: "repeat(auto-fill, 4px)",
                gap: "1px"
            }}>
                {[...blocks].map((v, i) => (
                    <div key={i}
                         title={`Block ${i}`}
                         style={{
                             width: 4,
                             height: 4,
                             background: v === 1 ? "#4ade80" : "#dddddd"
                         }}
                    />
                ))}
            </div>
        </div>
    );
}