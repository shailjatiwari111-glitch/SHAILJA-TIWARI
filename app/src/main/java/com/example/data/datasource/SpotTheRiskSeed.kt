package com.example.data.datasource

import com.example.data.model.LegalCategory
import com.example.data.model.SpotTheRiskDrill

/**
 * Simple list of "Spot the Risk" contract drills.
 * Add new drills by appending another SpotTheRiskDrill item to [contractDrills].
 */
object SpotTheRiskSeed {

  const val SESSION_DRILL_COUNT = 5

  val contractDrills: List<SpotTheRiskDrill> = listOf(
    SpotTheRiskDrill(
      id = "str_contract_01",
      title = "Unlimited Liability Trap",
      topic = LegalCategory.CONTRACT_LAW,
      scenario = "A small software startup is signing a standard service agreement with a large retail client.",
      clauseSegments = listOf(
        "The Vendor shall indemnify and hold Client harmless",
        "for all direct, indirect, consequential, and unlimited damages",
        "arising out of or relating to the Services."
      ),
      riskySegmentIndex = 1,
      rewriteOptions = listOf(
        "for direct damages proven by Client, capped at fees paid in the prior 12 months.",
        "for any conceivable business loss Client ever suffers across any project.",
        "for all indirect and punitive claims at the Client's sole discretion."
      ),
      saferRewriteIndex = 0,
      explanation = "Unlimited consequential liability can bankrupt a party over a minor breach.\nCapping liability at 12 months' fees and excluding indirect loss keeps risk proportional."
    ),
    SpotTheRiskDrill(
      id = "str_contract_02",
      title = "Silent Auto-Renewal Lock-In",
      topic = LegalCategory.CONTRACT_LAW,
      scenario = "Your client is leasing legal research software for a 1-year pilot.",
      clauseSegments = listOf(
        "This Agreement lasts one year",
        "and automatically renews for successive three-year terms unless cancelled by registered post 120 days prior,",
        "with full fees due upon renewal."
      ),
      riskySegmentIndex = 1,
      rewriteOptions = listOf(
        "and automatically locks the Client into five-year cycles unless waived in person.",
        "and renews only upon written confirmation, or month-to-month cancellable on 30 days' email notice.",
        "and renews perpetually without any notice or right of termination."
      ),
      saferRewriteIndex = 1,
      explanation = "Long multi-year evergreen renewals with rigid 120-day postal notice trap buyers.\nRequire written opt-in or a 30-day email cancellation window before renewal."
    ),
    SpotTheRiskDrill(
      id = "str_contract_03",
      title = "Unilateral Amendment Clause",
      topic = LegalCategory.CONTRACT_LAW,
      scenario = "A junior advocate reviews a retainer contract drafted by a corporate agency.",
      clauseSegments = listOf(
        "The Agency will invoice monthly for deliverables,",
        "and may unilaterally modify fees and payment terms at any time without notice or written consent,",
        "binding the Contractor immediately."
      ),
      riskySegmentIndex = 1,
      rewriteOptions = listOf(
        "and may cut Contractor pay retroactively whenever internal budgets shift.",
        "and may change any clause verbally through a manager's phone call.",
        "and may amend fees or terms only through a written addendum signed by both parties."
      ),
      saferRewriteIndex = 2,
      explanation = "One-sided price or scope changes destroy mutuality and make payment unpredictable.\nRequire mutual written consent before any variation takes effect."
    ),
    SpotTheRiskDrill(
      id = "str_contract_04",
      title = "Overbroad Non-Compete Ban",
      topic = LegalCategory.CONTRACT_LAW,
      scenario = "A departing consultant is asked to sign an exit agreement with a strict restriction.",
      clauseSegments = listOf(
        "Upon termination of this engagement,",
        "Consultant shall not practice law or work in any business nationwide for five years,",
        "and shall return all Client files."
      ),
      riskySegmentIndex = 1,
      rewriteOptions = listOf(
        "Consultant is permanently barred from earning a livelihood in the legal sector.",
        "Consultant shall not use Client's confidential information or solicit active Client accounts for 12 months.",
        "Consultant shall not advise any client anywhere in the world for ten years."
      ),
      saferRewriteIndex = 1,
      explanation = "Sweeping post-term non-competes are generally void as restraints on trade (S.27 ICA).\nReplace them with narrow confidentiality and non-solicitation covenants."
    ),
    SpotTheRiskDrill(
      id = "str_contract_05",
      title = "Punitive Delay Penalty",
      topic = LegalCategory.CONTRACT_LAW,
      scenario = "A logistics vendor is negotiating a deadline clause for regional deliveries.",
      clauseSegments = listOf(
        "Vendor shall deliver goods by the scheduled date;",
        "any one-hour delay triggers an immediate Rs. 50 lakh penalty regardless of actual loss,",
        "deductible from pending bills."
      ),
      riskySegmentIndex = 1,
      rewriteOptions = listOf(
        "delays beyond a 48-hour grace period incur liquidated damages of 0.5% of delayed order value per week, capped at 5%.",
        "every minute of delay requires Vendor to forfeit 200% of total annual revenue.",
        "Client may seize Vendor's fleet immediately upon any traffic delay."
      ),
      saferRewriteIndex = 0,
      explanation = "Extravagant penalties unrelated to actual harm risk dispute under Section 74 ICA.\nA capped, proportionate genuine pre-estimate with a grace period is fair and enforceable."
    ),
    SpotTheRiskDrill(
      id = "str_contract_06",
      title = "Background IP Grab",
      topic = LegalCategory.CONTRACT_LAW,
      scenario = "An independent developer is hired to customize a firm's case-tracking dashboard.",
      clauseSegments = listOf(
        "Developer hereby assigns to Client",
        "all deliverables, pre-existing proprietary libraries, and unrelated future inventions forever,",
        "effective upon execution of this agreement."
      ),
      riskySegmentIndex = 1,
      rewriteOptions = listOf(
        "every idea Developer creates during or after work hours for the next twenty years.",
        "all personal notebooks and prior open-source code created before this contract.",
        "new project deliverables upon full payment, while Developer retains pre-existing tools under a license to Client."
      ),
      saferRewriteIndex = 2,
      explanation = "Assigning pre-existing tools and future inventions strips the creator of their core toolkit.\nLimit assignment to paid deliverables and grant a non-exclusive license to background IP."
    ),
    SpotTheRiskDrill(
      id = "str_contract_07",
      title = "Forfeiture on Convenience Termination",
      topic = LegalCategory.CONTRACT_LAW,
      scenario = "A boutique firm accepts a milestone-based compliance project from a new buyer.",
      clauseSegments = listOf(
        "Client may terminate this Agreement for convenience at any time,",
        "whereupon all unpaid fees for already completed work are automatically forfeited,",
        "and both sides remain bound by confidentiality."
      ),
      riskySegmentIndex = 1,
      rewriteOptions = listOf(
        "without notice and with zero compensation even if 95% of work is already delivered.",
        "on 15 days' written notice, provided Client pays promptly for all milestones completed up to termination.",
        "and requires the firm to refund every prior milestone payment already cleared."
      ),
      saferRewriteIndex = 1,
      explanation = "Terminating for convenience while forfeiting earned fees invites unjust enrichment.\nAlways require written notice plus full payment for work performed prior to exit."
    ),
    SpotTheRiskDrill(
      id = "str_contract_08",
      title = "NDA Without Legal-Order Carve-Out",
      topic = LegalCategory.CONTRACT_LAW,
      scenario = "Two startups sign a mutual non-disclosure agreement before sharing financials.",
      clauseSegments = listOf(
        "Receiving Party shall protect Confidential Information with reasonable care",
        "and shall never disclose it under any circumstances, including court orders or statutory subpoenas,",
        "for a period of five years."
      ),
      riskySegmentIndex = 1,
      rewriteOptions = listOf(
        "and must actively conceal documents even when served with a binding High Court warrant.",
        "and faces criminal liability if an employee reads the file during an audit.",
        "and may disclose only to the extent compelled by law or court order after prompt notice to Disclosing Party."
      ),
      saferRewriteIndex = 2,
      explanation = "Barring disclosure under a valid court order puts a party in contempt of court.\nInclude a carve-out allowing legally compelled disclosure with prior notice where permitted."
    ),
    SpotTheRiskDrill(
      id = "str_contract_09",
      title = "No Force Majeure Relief",
      topic = LegalCategory.CONTRACT_LAW,
      scenario = "An event supplier commits to hosting a conference with strict delivery guarantees.",
      clauseSegments = listOf(
        "Supplier guarantees uninterrupted venue and catering services on the event date,",
        "and remains strictly liable for damages even if prevented by floods, strikes, or government lockdowns,",
        "with balance due seven days post-event."
      ),
      riskySegmentIndex = 1,
      rewriteOptions = listOf(
        "excused from breach during verified Force Majeure events, with prompt notice and fair refund of unused deposits.",
        "personally guaranteeing clear weather and uninterrupted public transport nationwide.",
        "paying double damages whenever a statutory curfew closes the venue."
      ),
      saferRewriteIndex = 0,
      explanation = "Assuming absolute liability for acts of God or lockdowns creates uninsurable risk.\nA balanced Force Majeure clause suspends performance and handles unused deposits fairly."
    ),
    SpotTheRiskDrill(
      id = "str_contract_10",
      title = "Unbounded Oral Promises & Waiver",
      topic = LegalCategory.CONTRACT_LAW,
      scenario = "A buyer is closing a B2B equipment contract after informal WhatsApp chats with sales staff.",
      clauseSegments = listOf(
        "This Agreement governs the sale of equipment,",
        "incorporates every informal sales chat as a binding warranty, and Buyer waives all statutory limitation periods,",
        "enforceable in Mumbai courts."
      ),
      riskySegmentIndex = 1,
      rewriteOptions = listOf(
        "treats casual coffee-break remarks as perpetual warranties with a 50-year claim window.",
        "supersedes prior informal chats via an Entire Agreement clause, while preserving statutory limitation rights.",
        "bars Buyer from ever approaching any court or tribunal even for fraud."
      ),
      saferRewriteIndex = 1,
      explanation = "Binding informal chats creates hidden warranties, and waiving limitation rights violates S.28 ICA.\nUse an Entire Agreement clause and respect statutory limitation periods."
    )
  )
}
