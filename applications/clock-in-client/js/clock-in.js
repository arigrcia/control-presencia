const gateway = new HttpAttendanceGateway("http://localhost:8080");
const form = document.getElementById("clock-form");
const message = document.getElementById("message");

form.addEventListener("submit", async event => {
    event.preventDefault();
    const type = event.submitter.dataset.type;
    const employee = document.getElementById("employee").value.trim();
    const building = document.getElementById("building").value.trim();
    try {
        await gateway.registerClockEvent(employee, building, type);
        show(`Clock ${type.toLowerCase()} registered for ${employee} at ${new Date().toLocaleTimeString()}`, "ok");
    } catch (error) {
        show(error.message, "error");
    }
});

function show(text, kind) {
    message.textContent = text;
    message.className = kind;
}