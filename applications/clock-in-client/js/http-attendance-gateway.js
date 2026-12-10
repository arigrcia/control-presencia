class HttpAttendanceGateway {
    constructor(baseUrl) {
        this.baseUrl = baseUrl;
    }

    async registerClockEvent(employee, building, type) {
        const response = await fetch(`${this.baseUrl}/clock-events`, {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({
                ts: new Date().toISOString(),
                ss: "clock-in-client",
                employee: employee,
                building: building,
                type: type
            })
        });
        if (!response.ok) throw new Error((await response.json()).message);
    }
}