Contributions:

Notes:
Meetings in person and discord to discuss areas of concern and improvement.
Regular checkups on social media if team members were unavailable and what can be done to track progress.
Due to in person meetings, code was worked on particular devices with multiple contributions.

Karmveer:
Worked on Domain Model with George
Programmed the REST Endpoints on concertResource Class.
Worked on the unit test cases.
Login Authentication to Validate Users
Configuring the URI’s in the client package

George:
Created the initial Domain Model and edited it with Karmveer
Worked with Karmveer on the initial loading technique implementation.
Worked on the publish/ subscribe unit test cases.
Helped plan UML Diagram

Manbir:
Created UML class diagram for the domain model.
Added instances of Eager fetching and Lazy Loading techniques to the domain model where 
appropriate and justified why choices were made.
Implemented Pessimistic Locking to the Concert Resource File and explained use of this concurrency method.
Increased code comprehension by commenting and explaining methodology.
Worked on some endpoints with Karmveer in person/ on discord.


Concurrency Control:

Pessimistic locking can be used to mitigate concurrency errors such as double bookings in the web service. 
We have incorporated Pessimistic Read and Write locks due to the nature of concert booking platforms where various 
individuals may attempt to reserve overlapping seats for popular events. As a result we wanted to ensure that the 
service is not prone to the high collision rates. While optimistic locking can reduce contention, its reliance on 
conflict detection after modifications can lead to more frequent retries and lower performance. 
Therefore pessimistic locking was the more suitable choice since it ensures data consistency and minimising collisions.

Domain Model:

Implementation of Lazy Loading/ Eager Fetching:

User Class:
Association: concerts
Fetching Method: FetchType.LAZY

Concert Class:
Association: performers
Fetching Method: FetchType.EAGER

Booking Class:
Associations:
user: FetchType.LAZY
seats: FetchType.LAZY
concert: FetchType.LAZY

In the User class, concerts are linked using a lazy fetching technique which optimises resource usage by 
loading information when it is required. On the other hand, in the Concert class the performer data is linked 
using an eager fetching technique since performer information is typically required when displaying concert information. 
The booking class utilises lazy fetching for associations like user, seats and concert to prioritise performance by 
loading entities when explicitly required. The cascading operations are handled by JPA Hibernate where changes to an 
entity will automatically be applied to other entities further associated when required. The domain model is designed 
with best practices to enable scalability.

Design Choice for Class Diagram Justification:

The UML diagram uses a crow's foot notation to specify the use case and interaction between each class. 
The structure of the domain model also ensures that the implementation accounts for which 
classes can access attributes in associated classes.

<img src="C:\Users\GGPC\Desktop\COMPSCI 331\Group Project\331 Project UML Domain Model.jpg"/>
