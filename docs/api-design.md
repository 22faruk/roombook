# Entities

## Location
Location of a booked room. (not the room itself!). 
Attributes:  
- name:string
- address:string
- region:string
- openingHours:OpeningHours

## Opening Hours - Object
Attributes:
- fromDay:DayOfWeek
- toDay:DayOfWeek
- fromTime:LocalTime
- toTime:LocalTime

All four attributes are required.

## Room
n:1 to Location since one Location has n rooms.
Attributes:
- name:string
- floor:string
- capacity:int
- equipment:Equipment (optional)
- powerKw:double
- (private_key)location:(public_key)

## Equipment - enum
- BEAMER
- WHITEBOARD

## Booking
- booker:string
- count:int
- startTime:ZonedDateTime
- endTime:ZonedDateTime
- status:BookingStatus
- (private_key)room:Room(publick_key)

## BookingStatus - enum
- CONFIRMED
- CANCELED

# API - url: .../api/v1

## LocationController /locations
- GET /: Get locations - returns every location with {id, name}
  - Status: 200
- GET /{id}: Get location by id - returns location with all of its properties
  - Status: 200, 404 (location not found)
- POST /: Create a location - body {name, address, region, openingHours}, all required; returns created location
  - Status: 201 (with Location header), 400 (validation failed), 403 (not a facility manager)
- GET /{id}/rooms: Get rooms by location id: returns every room of one location with {id, name}
  - Status: 200 (empty list if the location has no rooms), 404 (location not found)
- PATCH /{id}: UpdateLocation - RequestBody with only one attribute (or many connected attributes) - returns changed Location
  - Status: 200, 400 (validation failed), 403 (not a facility manager), 404 (location not found)
- DELETE /{id}: delete Location - success: 204 No Content
  - Status: 204, 403 (not a facility manager), 404 (location not found), 409 (location still has rooms)

## RoomController /rooms
- GET /: Get rooms - returns every room with {id, name}
  - Status: 200
- GET /{roomId}: Get room details - returns room with all of its properties
  - Status: 200, 404 (room not found)
- POST /: Create a room - body {locationId, name, floor, capacity, equipment, powerKw}; returns created room
  - Status: 201 (with Location header), 400 (validation failed), 403 (not a facility manager), 404 (location not found)
- PATCH /{roomId}: Update room - only the given attributes change; the location cannot be changed; returns changed room
  - Status: 200, 400 (validation failed), 403 (not a facility manager), 404 (room not found)
- DELETE /{roomId}: Delete room
  - Status: 204, 403 (not a facility manager), 404 (room not found), 409 (room has bookings, including cancelled ones)
- POST /{id}: Book a room - body {booker, count, startTime, endTime}; create a "CONFIRMED" booking; Return Booking AND Room AND Location (in case, booker wants to validate the booking)
  - Status: 201 (with Location header), 400 (validation failed: not on 15-minute grid, duration < 15 min or > 8 h, start in the past, outside opening hours, spans more than one day, attendee count < 1 or above room capacity), 404 (room not found), 409 (overlaps a confirmed booking of this room)

## BookingController /bookings
- PATCH /{id}: Cancel Booking - returns Booking with updated status
  - Status: 200, 403 (someone else's booking and not a facility manager), 404 (booking not found), 409 (already cancelled or already started)
- GET /: Show bookings - returns every booking the current user is allowed to see, as {id, startTime, endTime}. Which bookings that are is derived from the user's roles: employees see their own, facility managers see all.
  - Status: 200 (empty list if none)
- GET /{id}: Show booking details
  - Status: 200, 403 (someone else's booking and not a facility manager), 404 (booking not found)

## Current limitations
- No authentication yet (W7): booker comes from the request body, 403 is never returned, everyone sees and cancels every booking
- Opening hours are evaluated in Europe/Berlin
- Parallel requests can double book a room (locking planned for W5)

## Status codes for all endpoints
- 400: request body or parameter is malformed or fails validation
- 401: not authenticated (once security is added, W7)
- 403: authenticated, but the role or ownership does not allow it
- 500: unexpected server error
- Error responses use one format (Problem Details, RFC 9457; planned for W3)

